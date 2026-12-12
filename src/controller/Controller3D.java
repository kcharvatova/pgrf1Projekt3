package controller;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerGraphics;
import renderer.WireRenderer;
import solid.*;
import transforms.*;
import view.Panel;

import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class Controller3D {
    private final Panel panel;
    private LineRasterizer lineRasterizer;

    private WireRenderer renderer;

    private Solid axisX, axisY, axisZ;
    private Solid pyramid, cylinder, sphere;
    private Solid ferguson, bezier, coons, sineCurve;

    private Solid activeSolid = null;

    private Camera camera;
    private Mat4 proj;

    //posledni poloha mysi (pocita se z ni posun pri rozhlizeni)
    private int lastX, lastY;
    //perspektivni projekce = true, pravouhla projekce = false;
    private boolean perspective = true;

    public Controller3D(Panel panel) {
        this.panel = panel;

        lineRasterizer = new LineRasterizerGraphics(panel.getRaster());
        renderer = new WireRenderer(lineRasterizer, panel.getRaster().getWidth(), panel.getRaster().getHeight());

        // Vytvořím kameru
        camera = new Camera()
                .withPosition(new Vec3D(0.2, -1.5, 1))
                .withAzimuth(Math.toRadians(90))
                .withZenith(Math.toRadians(-25))
                .withFirstPerson(true);

        // Předám view matici rendereru
        renderer.setView(camera.getViewMatrix());

        // Vytvořím projekční matici
        proj = new Mat4PerspRH(
                Math.toRadians(90),
                panel.getRaster().getHeight() / (double) panel.getRaster().getWidth(),
                0.1,
                100
        );

        // Předám proj matici rendereru
        renderer.setProj(proj);

        // Solids

        //osy
        axisX = new AxisX();
        axisY = new AxisY();
        axisZ = new AxisZ();

        // telesa
        pyramid = new Pyramid();
        cylinder = new Cylinder();
        sphere = new Sphere();

        pyramid.setTranslation(0.5, 0, 0);
        cylinder.setTranslation(-0.5, 0, 0);
        sphere.setTranslation(0, 0, 0);

        // krivky
        ferguson = new Curve(Cubic.FERGUSON);
        bezier = new Curve(Cubic.BEZIER);
        coons = new Curve(Cubic.COONS);
        sineCurve = new SineCurve();

        ferguson.setTranslation(0.3, 0.5, 0);
        bezier.setTranslation(1, 0.5, 0.3);
        coons.setTranslation(-0.6, 0.7, 0);
        sineCurve.setTranslation(0.4, -0.3, 0.9);

        initListeners();

        drawScene();
    }

    private void initListeners() {
        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                //vybrani aktivniho telesa klavesami
                if (e.getKeyCode() == KeyEvent.VK_1){
                    selectSolid(pyramid);
                }

                if (e.getKeyCode() == KeyEvent.VK_2){
                    selectSolid(cylinder);
                }

                if (e.getKeyCode() == KeyEvent.VK_3){
                    selectSolid(sphere);
                }

                if (e.getKeyCode() == KeyEvent.VK_4){
                    selectSolid(ferguson);
                }

                if (e.getKeyCode() == KeyEvent.VK_5){
                    selectSolid(bezier);
                }

                if (e.getKeyCode() == KeyEvent.VK_6){
                    selectSolid(coons);
                }

                //posun aktivniho telesa
                if (activeSolid != null) {
                    // posunuti aktivniho telesa
                    if (e.getKeyCode() == KeyEvent.VK_LEFT){
                        activeSolid.translate(-0.1, 0, 0);
                    }
                    if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
                        activeSolid.translate(0.1, 0, 0);
                    }
                    if (e.getKeyCode() == KeyEvent.VK_UP){
                        activeSolid.translate(0, 0.1, 0);
                    }
                    if (e.getKeyCode() == KeyEvent.VK_DOWN){
                        activeSolid.translate(0, -0.1, 0);
                    }
                    if (e.getKeyCode() == KeyEvent.VK_PAGE_UP){
                        activeSolid.translate(0, 0, 0.1);
                    }
                    if (e.getKeyCode() == KeyEvent.VK_PAGE_DOWN){
                        activeSolid.translate(0, 0, -0.1);
                    }
                    // rotace aktivniho telesa kolem osy z
                    if (e.getKeyCode() == KeyEvent.VK_R){
                        activeSolid.rotate(Math.toRadians(15));
                    }
                    if (e.getKeyCode() == KeyEvent.VK_F){
                        activeSolid.rotate(Math.toRadians(-15));
                    }
                    // zmena meritka aktivniho telesa
                    if (e.getKeyCode() == KeyEvent.VK_O){
                        activeSolid.scaleBy(1.1);
                    }
                    if (e.getKeyCode() == KeyEvent.VK_K){
                        activeSolid.scaleBy(0.9);
                    }
                }
                // pohyb kamery
                if (e.getKeyCode() == KeyEvent.VK_W){
                    camera = camera.forward(0.2);
                }
                if (e.getKeyCode() == KeyEvent.VK_S){
                    camera = camera.backward(0.2);
                }
                if(e.getKeyCode() == KeyEvent.VK_A) {
                    camera = camera.left(0.5);
                }
                if (e.getKeyCode() == KeyEvent.VK_D){
                    camera = camera.right(0.2);
                }

                //natoceni kamery doprava a doleva
                if (e.getKeyCode() == KeyEvent.VK_Q){
                    camera = camera.addAzimuth(Math.toRadians(5));
                }
                if (e.getKeyCode() == KeyEvent.VK_E){
                    camera = camera.addAzimuth(Math.toRadians(-5));
                }

                //pohyb kamery nahoru a dolu
                if (e.getKeyCode() == KeyEvent.VK_SHIFT){
                    camera = camera.up(0.2);
                }
                if (e.getKeyCode() == KeyEvent.VK_CONTROL){
                    camera = camera.down(0.2);
                }
                // zmena projekce
                if (e.getKeyCode() == KeyEvent.VK_P){
                    perspective = !perspective;
                    updateProjection();
                }
                // camera je nemenna
                renderer.setView(camera.getViewMatrix());
                drawScene();
            }
        });

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                // odkud se zacalo tahnout
                lastX = e.getX();
                lastY = e.getY();
            }
        });

        panel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                // posun mysi od minule polohy v pixelech
                int dx = e.getX() - lastX;
                int dy = e.getY() - lastY;
                lastX = e.getX();
                lastY = e.getY();

                camera = camera.addAzimuth(dx * Math.toRadians(0.2));
                camera = camera.addZenith(dy * Math.toRadians(0.2));

                // camera je nemenna
                renderer.setView(camera.getViewMatrix());
                drawScene();
            }
        });
    }

    private void drawScene() {
        panel.getRaster().clear();
        renderer.render(List.of(axisX, axisY, axisZ, pyramid, cylinder, sphere, bezier, coons, ferguson, sineCurve));
        panel.repaint();
    }
    // oznacni teleso jako aktivni a predchozi aktivni odznaci
    private void selectSolid(Solid solid) {
        if (activeSolid != null){
            activeSolid.setActive(false);
        }
        activeSolid = solid;
        activeSolid.setActive(true);
    }

    // vytvori novou projekcni matici a preda ji rendereru
    private void updateProjection() {
        double width = panel.getRaster().getWidth();
        double height = panel.getRaster().getHeight();
        if (perspective) {
            // perspektivni
            proj = new Mat4PerspRH(Math.toRadians(90), height / width, 0.1, 100);
        }
        else {
            // pravouhla
            proj = new Mat4OrthoRH(6, 6 * height / width, 0.1, 100);
        }
        renderer.setProj(proj);
    }
}

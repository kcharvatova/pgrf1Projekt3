package controller;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerGraphics;
import renderer.WireRenderer;
import solid.*;
import transforms.*;
import view.Panel;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

public class Controller3D {
    private final Panel panel;
    private LineRasterizer lineRasterizer;

    private WireRenderer renderer;

    private Solid axisX, axisY, axisZ;
    private Solid pyramid, cylinder, sphere;

    private Solid activeSolid = null;

    private Camera camera;
    private Mat4 proj;

    private double angle = 0;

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

        axisX = new AxisX();
        axisY = new AxisY();
        axisZ = new AxisZ();

        pyramid = new Pyramid();
        cylinder = new Cylinder();
        sphere = new Sphere();

        pyramid.setTranslation(0.5, 0, 0);
        cylinder.setTranslation(-0.5, 0, 0);
        sphere.setTranslation(0, 0, 0);

        initListeners();

        drawScene();
    }

    private void initListeners() {
        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_1){
                    selectSolid(pyramid);
                }

                if (e.getKeyCode() == KeyEvent.VK_2){
                    selectSolid(cylinder);
                }

                if (e.getKeyCode() == KeyEvent.VK_3){
                    selectSolid(sphere);
                }

                if (activeSolid != null) {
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
                    if (e.getKeyCode() == KeyEvent.VK_R){
                        activeSolid.rotate(Math.toRadians(15));
                    }
                    if (e.getKeyCode() == KeyEvent.VK_F){
                        activeSolid.rotate(Math.toRadians(-15));
                    }
                    if (e.getKeyCode() == KeyEvent.VK_P){
                        activeSolid.scaleBy(1.1);
                    }
                    if (e.getKeyCode() == KeyEvent.VK_O){
                        activeSolid.scaleBy(0.9);
                    }
                }

                if(e.getKeyCode() == KeyEvent.VK_A) {
                    camera = camera.left(0.5);
                    renderer.setView(camera.getViewMatrix());
                }

                drawScene();
            }
        });
    }

    private void drawScene() {
        panel.getRaster().clear();

        renderer.render(List.of(axisX, axisY, axisZ, pyramid, cylinder, sphere));


        panel.repaint();
    }

    private void selectSolid(Solid solid) {
        if (activeSolid != null){
            activeSolid.setActive(false);
        }
        activeSolid = solid;
        activeSolid.setActive(true);
    }
}

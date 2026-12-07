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

    private Solid arrow;
    private Solid axisX, axisY, axisZ;
    private Solid pyramid;
    private Solid cylinder;
    private Solid sphere;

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
        arrow = new Arrow();

        axisX = new AxisX();
        axisY = new AxisY();
        axisZ = new AxisZ();

        pyramid = new Pyramid();
        pyramid.setModel(new Mat4Transl(0.5, 0, 0));

        cylinder = new Cylinder();
        cylinder.setModel(new Mat4Transl(-0.5, 0, 0));

        sphere = new Sphere();
        sphere.setModel(new Mat4Transl(0, 0, 0));
        initListeners();

        drawScene();
    }

    private void initListeners() {
        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode() == KeyEvent.VK_LEFT) {
                    angle += 15;
                    arrow.setModel(new Mat4RotZ(Math.toRadians(angle)));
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
}

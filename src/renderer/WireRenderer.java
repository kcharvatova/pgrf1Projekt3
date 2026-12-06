package renderer;

import rasterize.LineRasterizer;
import solid.Solid;
import transforms.Mat4;
import transforms.Point3D;
import transforms.Vec3D;

import java.util.List;

public class WireRenderer {
    private int width, height;

    private LineRasterizer lineRasterizer;

    private Mat4 view;
    private Mat4 proj;

    public WireRenderer(LineRasterizer lineRasterizer, int width, int height) {
        this.width = width;
        this.height = height;
        this.lineRasterizer = lineRasterizer;
    }

    public void render(Solid solid) {
        for (int i = 0; i < solid.getIb().size() - 1; i += 2) {
            // index A
            int indexA = solid.getIb().get(i);
            // index B
            int indexB = solid.getIb().get(i + 1);
            // Point A
            Point3D pA = solid.getVb().get(indexA);
            // Point B
            Point3D pB = solid.getVb().get(indexB);

            // Model space -> world space
            pA = pA.mul(solid.getModel());
            pB = pB.mul(solid.getModel());
            // World space -> view space
            pA = pA.mul(view);
            pB = pB.mul(view);
            // View space -> clip space
            pA = pA.mul(proj);
            pB = pB.mul(proj);

            pA = pA.mul(solid.getModel()).mul(view).mul(proj);
            pB = pB.mul(solid.getModel()).mul(view).mul(proj);

            // Jsem v clip space
            // TODO: Ořezání

            // TODO: Dehomogenizace
            // Po dehomogenizaci je vhodné zavolat point.ingoreW() a dále pracovat s instancí třídy Vec3D


            // Jsme v NDC
            // TODO: Transformace do okna obrazovky


            // TODO: Rasterizace
            /*
            lineRasterizer.rasterize(
                    (int) Math.round(vA.getX()),
                    (int) Math.round(vA.getY()),
                    (int) Math.round(vB.getX()),
                    (int) Math.round(vB.getY())
            );
             */
        }

    }

    public void render(List<Solid> solids) {
        // TODO: implementovat
    }

    public void setView(Mat4 view) {
        this.view = view;
    }

    public void setProj(Mat4 proj) {
        this.proj = proj;
    }
}

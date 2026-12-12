package renderer;

import rasterize.LineRasterizer;
import solid.Solid;
import transforms.Mat4;
import transforms.Point3D;
import transforms.Vec3D;
import model.Point2D;

import java.util.ArrayList;
import java.util.List;
// prevadi 3D telesa na 2D usecky
public class WireRenderer {
    private int width, height;

    private LineRasterizer lineRasterizer;
    //view matice
    private Mat4 view;
    //projection matice
    private Mat4 proj;

    public WireRenderer(LineRasterizer lineRasterizer, int width, int height) {
        this.width = width;
        this.height = height;
        this.lineRasterizer = lineRasterizer;
    }

    //vykresli jedno teleso
    public void render(Solid solid) {

        lineRasterizer.setColor(solid.getColor());

        //kazdy vrchol telesa transformuje pouze jednou, i kdyz patri do vice hran
        List <Point3D> transformed = new ArrayList<>();
        for (Point3D p : solid.getVb()){
            transformed.add(p.mul(solid.getModel()) // -> world space
                    .mul(view) // -> view space
                    .mul(proj)); // -> clip space
        }
        //index buffer rika, ktere dva body se spoji do usecky, dvojice indexu za sebou tvori jednu hranu (proto i+=2)
        for (int i = 0; i < solid.getIb().size() -1; i+=2){
            //z index bufferu se nejdriv vytahne index vrcholu, kde hrana zacina a pak se z transformed dostane spravny, jiz pretransformovany vrchol
            Point3D pA = transformed.get(solid.getIb().get(i));
            Point3D pB = transformed.get(solid.getIb().get(i+1));

            drawClipLine(pA, pB);
        }

    }

    //vykresli vice teles tak, ze vykresli kazde zvlast
    public void render(List<Solid> solids) {
        for (Solid s : solids) {
            render(s);
        }
    }

    // overi, jestli je bod uvnitr zobrazovaciho objemu
    private boolean isInside(Point3D p) {
        double w = p.getW();
        // w <= 0 znamena, ze je bod za kamerou (nikdy nekreslime)
        return w > 0
                && p.getX() >= -w && p.getX() <= w
                && p.getY() >= -w && p.getY() <= w
                && p.getZ() >= 0 && p.getZ() <= w;
    }
    //orizne, prevede do okna a vykresli jednu usecku zadanou body v clip space
    private void drawClipLine(Point3D pA, Point3D pB) {
        //pokud je jeden krajni bod mimo objem, celou usecku zahodime
        if (!isInside(pA) || !isInside(pB)) {
            return;
        }

        Point2D a = transformToWindow(pA);
        Point2D b = transformToWindow(pB);

        lineRasterizer.rasterize(a.getX(), a.getY(), b.getX(), b.getY());
    }
    //clip space -> dehomogenizace (NDC) -> souradnice v okne
    private Point2D transformToWindow(Point3D p){
        //vynasobi vsechna cisla 1/w a pak odhodi w
        Vec3D v = p.mul(1 / p.getW()).ignoreW();
        // prevede souradnice do okna
        int x = (int) Math.round((v.getX() + 1) * (width - 1) / 2.0);
        int y = (int) Math.round((1 - v.getY()) * (height - 1) / 2.0);
        return new Point2D(x, y);
    }

    public void setView(Mat4 view) {
        this.view = view;
    }

    public void setProj(Mat4 proj) {
        this.proj = proj;
    }
}

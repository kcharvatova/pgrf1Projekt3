package solid;

import transforms.Mat4;
import transforms.Mat4Identity;
import transforms.Mat4RotZ;
import transforms.Mat4Scale;
import transforms.Mat4Transl;
import transforms.Point3D;
import transforms.Vec3D;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class Solid {
    // vertex buffer (body telesa v model space)
    protected List<Point3D> vb = new ArrayList<>();
    // index buffer (dvojice indexu vb, kazda dvojice = jedna hrana)
    protected List<Integer> ib = new ArrayList<>();

    // vysledna modelova matice
    protected Mat4 model = new Mat4Identity();

    //barva telesa
    protected int color = 0xff97ca;

    // je teleso prave vybrane?
    private boolean active = false;
    // posunuti
    private Vec3D translation = new Vec3D(0, 0, 0);
    // rotace kolem osy Z
    private double rotationZ = 0;
    // meritko
    private double scale = 1;

    public List<Point3D> getVb() {
        return vb;
    }

    public List<Integer> getIb() {
        return ib;
    }

    // prida do ib dalsi indexy
    protected void addIndices(Integer... i) {
        ib.addAll(Arrays.asList(i));
    }

    public Mat4 getModel() {
        return model;
    }

    public void setModel(Mat4 model) {
        this.model = model;
    }

    // pokud je teleso aktivni, bude vykresleno zlute
    public int getColor() {
        return active ? 0xffff00 : color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public void setActive(boolean active){
        this.active = active;
    }

    // nastavi pocatecni polohu telesa
    public void setTranslation(double x, double y, double z){
        translation = new Vec3D(x, y, z);
        updateModel();
    }

    // posune teleso
    public void translate(double dx, double dy, double dz){
        translation = translation.add(new Vec3D(dx, dy, dz));
        updateModel();
    }

    // otoci teleso kolem osy Z o uhel v radianech
    public void rotate(double angle){
        rotationZ += angle;
        updateModel();
    }

    // zmensi/zvetsi
    public void scaleBy(double k){
        scale *= k;
        updateModel();
    }

    //slozi modelovou matici
    private void updateModel() {
        setModel(new Mat4Scale(scale)
                .mul(new Mat4RotZ(rotationZ))
                .mul(new Mat4Transl(translation)));
    }
}

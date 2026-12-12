package solid;

import transforms.Point3D;
import transforms.Mat4;
import transforms.Cubic;

public class Curve extends Solid{

    public Curve(Mat4 baseMat){
        Cubic cubic = new Cubic(baseMat,
                new Point3D(0, 0, 0),
                new Point3D(0.5, 0, 1),
                new Point3D(1, 0, 1),
                new Point3D(1.5, 0, 0));
        // na kolik usecek je krivka rozdelena
        int n = 30;
        // prida body do vb
        for (int i = 0; i <= n; i++){
            vb.add(cubic.compute((double) i / n));
        }
        // ib, spoji kazdy bod s nasledcujicim
        for (int i = 0; i < n; i++){
            addIndices(i, i + 1);
        }

    }
}

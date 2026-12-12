package solid;

import transforms.Point3D;

public class SineCurve extends Solid{

    public SineCurve() {
        // na kolik usecek je krivka rozdelena
        int n = 100;
        // kolik celych vln udela
        int periods = 3;
        // vyska vlny
        double amplitude = 0.5;

        // vb
        for (int i = 0; i <= n; i ++) {
            // parametr t
            double t = i / (double) n;
            double x = t;
            double y = t;
            // z kmita jako sinus
            double z = amplitude * Math.sin(2 * Math.PI * periods * t);

            vb.add(new Point3D(x, y, z));
        }
        // ib
        for (int i = 0; i < vb.size() - 1; i++) {
            addIndices(i, i+1);
        }
    }
}

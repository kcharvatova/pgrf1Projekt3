package solid;

import transforms.Point3D;

public class Cylinder extends Solid{

    public Cylinder() {
        // pocet stran vepsanych do kruznice
        int n = 13;
        // polomer podstavy
        double r = 0.5;

        //spodni podstava, vrcholy v0 az v(n-1), z =0
        for (int i =0; i < n; i++){
            double angle = 2 * Math.PI * i / n;
            vb.add(new Point3D(r * Math.cos(angle), r * Math.sin(angle), 0));
        }

        //horni podstava, vrcholy vn az v(2n-1), z = 1
        for (int i = 0; i < n; i++){
            double angle = 2 * Math.PI * i / n;
            vb.add(new Point3D(r * Math.cos(angle), r * Math.sin(angle), 1));
        }

        for (int i = 0 ; i < n ; i++){
            // %n zajisti, ze se posledni bod spoji s prvnim
            int next = (i+1) % n;

            //hrana spodni podstavy
            addIndices(i, next);
            //hrana horni podstavy
            addIndices(n+i, n+next);
            //hrana mezi bodem spodni podstavy a bodem horni podstavy
            addIndices(i, n+i);
        }
    }
}

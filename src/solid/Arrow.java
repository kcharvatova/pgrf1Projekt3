package solid;

import transforms.Point3D;

public class Arrow extends Solid {

    public Arrow() {
        // naplnit vb (model space - <-1;1>)
        // v0
        vb.add(new Point3D(0, 0, 0));
        // v1
        vb.add(new Point3D(0.8, 0, 0));
        // v2
        vb.add(new Point3D(0.8, -0.2, 0));
        // v3
        vb.add(new Point3D(1, 0, 0));
        // v4
        vb.add(new Point3D(0.8, 0.2, 0));

        // naplnit ib
//        // v0 - v1
//        ib.add(0);
//        ib.add(1);
//        // v2 - v3
//        ib.add(2);
//        ib.add(3);
//        // v2 - v4
//        ib.add(2);
//        ib.add(4);
//        // v4 - v3
//        ib.add(4);
//        ib.add(3);

        addIndices(
                0,1,
                2,3,
                2,4,
                4,3
        );
    }
}

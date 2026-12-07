package solid;

import transforms.Point3D;

public class Pyramid extends Solid{

    public Pyramid(){
        //podstava
        vb.add(new Point3D(0, 0, 0));
        vb.add(new Point3D(1, 0, 0));
        vb.add(new Point3D(1, 1, 0));
        vb.add(new Point3D(0, 1, 0));

        //vrchol
        vb.add(new Point3D(0.5, 0.5, 1));

        addIndices(
                // hrany podstavy
                0, 1,
                1, 2,
                2, 3,
                3, 0,
                // hrany od vrcholu k rohům podstavy
                0, 4,
                1, 4,
                2, 4,
                3, 4
        );

    }
}

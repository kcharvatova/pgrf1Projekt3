package solid;

import transforms.Point3D;

public class AxisX extends Solid{

    public AxisX() {
        //pocatek
        vb.add(new Point3D(0,0,0));
        //konec osy
        vb.add(new Point3D(1, 0, 0));

        addIndices(0, 1);

        color = 0xff0000;
    }
}

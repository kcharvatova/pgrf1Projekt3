package solid;

import transforms.Point3D;

public class AxisY extends Solid{

    public AxisY(){
        //pocatek
        vb.add(new Point3D(0, 0, 0));
        //konec osy
        vb.add(new Point3D(0, 1, 0));

        addIndices(0, 1);

        color = 0x00ff00;

    }
}

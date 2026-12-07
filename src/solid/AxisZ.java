package solid;

import transforms.Point3D;

public class AxisZ extends Solid{

    public AxisZ(){
        //pocatek
        vb.add(new Point3D(0, 0, 0));
        //konec osy
        vb.add(new Point3D(0, 0, 1));

        addIndices(0, 1);

        color = 0x0000ff;
    }
}

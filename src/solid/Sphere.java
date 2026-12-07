package solid;

import transforms.Point3D;

// koule: sklada se z rovnobezek (vodorovne kruznice) a poledniku (pulkruznice od polu k polu)
public class Sphere extends Solid {

    public Sphere() {
        // pocet pasu, na ktere je koule rozdelena
        int rings = 8;
        // pocet dilu, na ktere je rozdelena kazda rovnobezka -> pocet poledniku
        int segments = 16;
        double r = 0.5;

        // vrcholy
        // i = cislo rovnobezky, i = 0 je jizni pol, i = rings je severni pol
        for (int i = 0; i <= rings ; i++){
            // zemepisna sirka
            double latitude = -Math.PI / 2 + Math.PI * i /rings;
            // j = cislo bodu na dane rovnobezce
            for (int j = 0; j < segments ; j++){
                //zemepisna delka
                double longitude = 2 * Math.PI * j / segments;
                // prevod ze sferickych souradnic na kartezske
                //cos(latitude) je polomer dane rovnobezky (na rovniku nejvetsi, na polech 0)
                //sin(latitude) je vyska bodu nad rovinou rovniku
                vb.add(new Point3D(
                        r * Math.cos(latitude) * Math.cos(longitude),
                        r * Math.cos (latitude) * Math.sin(longitude),
                        r * Math.sin(latitude)
                ));
            }
        }
        //hrany
        for (int i = 0; i <= rings; i++){
            for (int j = 0; j < segments; j++){
                // index bodu j na rovnobezce i (kazda rovnobezka ma segments bodu za sebou)
                int current = i * segments + j;
                // sousedni bod na stejne rovnobeze, % segments zajistuje spojeni posledniho bodu s prvnim
                int nextInRing = i * segments + (j + 1) % segments;

                //hrana rovnobezky: spoji sousedni body na teze kruznici
                addIndices(current, nextInRing);

                //hrana poledniku: spoji bod s bodem o rovnobezku vys (stejne j), z posledni rovnobezky uz nic nevede
                if (i < rings){
                    addIndices(current, current + segments);
                }
            }
        }
    }
}

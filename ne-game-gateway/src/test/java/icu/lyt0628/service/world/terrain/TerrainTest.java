//package icu.lyt0628.service.world.terrain;
//
//import icu.lyt0628.image.*;
//import org.junit.jupiter.api.Test;
//import top.kzre.neframework.engine.HeightMapImpl;
//import top.kzre.neframework.engine.Terrain;
//import top.kzre.neframework.engine.TerrainDataImpl;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//
//class TerrainTest {
//
//    @Test
//    void constructMeshModel() {
//        ImageReaderFactory imageReaderFactory = new DefaultImageReaderFactory();
//        ImageReader rawReader = imageReaderFactory.create(ImageFormat.RAW_PC_16);
//        Image image = rawReader.read("D:\\terrain.raw", 513, 513);
//        float[] mapData = new float[image.pixels().length];
//        for (int i = 0; i < image.pixels().length; i++) {
//            mapData[i] = image.pixels()[i].r(); // 每个通道都一样，蜕变取一个就好
//        }
//        HeightMapImpl heightMap = new HeightMapImpl(image.width(), mapData);
//        TerrainDataImpl terrainData = new TerrainDataImpl(heightMap, 1000f, 1000f, 600f,
//                1024);
//
//        Terrain terrain = new Terrain();
//        terrain.setTerrainData(terrainData);
//        terrain.constructMeshModel();
//        assertEquals(20.8936f, terrain.getHeight(48.8281f, 48.8281f), 0.01f);
//        assertEquals(0f, terrain.getHeight(265.625f, 253.906f), 0.01f);
//        // 直接从Unity导入Blender的情况下，在Blender中对应为 expected:z, localx: -y, localz: x
//        assertEquals(22.5417f, terrain.getHeight(46.875f, 50.7812f ), 0.01f); //50.7812f
//        assertEquals(14.5028f, terrain.getHeight(41.0156f, 46.875f), 0.01f); // 41.0156f
//        assertEquals(1.070066f, terrain.getHeight(101.0989f, 70.49826f), 0.01f); // 101.0989f
//    }
//
//
//}
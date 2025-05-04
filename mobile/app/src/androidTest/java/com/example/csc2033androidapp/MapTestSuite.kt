package com.example.csc2033androidapp

import com.example.csc2033androidapp.com.example.csc2033androidapp.HeatmapServiceTest
import org.junit.runner.RunWith
import org.junit.runners.Suite

/**
 * Test suite that runs all map-related tests together
 */
@RunWith(Suite::class)
@Suite.SuiteClasses(
    MapSectionTest::class,
    HeatmapTest::class,
    MapNavigationTest::class,
    HeatmapUtilsTest::class,
    HeatmapServiceTest::class
)
class MapTestSuite
package Test;

import Test.DirectionTest;
import Test.GameStateTest;
import Test.FoodTest;
import Test.SnakeTest;
import Test.ParticleSystemTest;
import Test.SoundManagerTest;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
        DirectionTest.class,
        GameStateTest.class,
        FoodTest.class,
        SnakeTest.class,
        ParticleSystemTest.class,
        SoundManagerTest.class
})
public class SnakeGameTestSuite {
    // 这是一个测试套件，用于运行所有测试
}
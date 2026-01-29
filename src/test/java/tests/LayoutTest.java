package tests;

import java.io.File;
import java.util.List;

import org.checkerframework.checker.handles.HandleChecker;
import org.checkerframework.checker.handles.LayoutChecker;
import org.checkerframework.framework.test.CheckerFrameworkPerDirectoryTest;
import org.junit.runners.Parameterized.Parameters;

/**
 * Test runner for tests of the Layout Checker.
 *
 * <p>Tests appear as Java files in the {@code tests/layouts} folder. To add a new test case,
 * create a Java file in that directory. The file contains "// ::" comments to indicate expected
 * errors and warnings; see
 * https://github.com/typetools/checker-framework/blob/master/checker/tests/README .
 */
public class LayoutTest extends CheckerFrameworkPerDirectoryTest {

    public LayoutTest(List<File> testFiles) {
        super(
            testFiles,
            LayoutChecker.class,
            "layouts",
            "-Anomsgtext",
            "-Astubs=stubs/",
            "-nowarn",
            "-AfailOnEmptyInput=true"
        );
    }

    @Parameters
    public static String[] getTestDirs() {
        return new String[]{"layouts"};
    }
}

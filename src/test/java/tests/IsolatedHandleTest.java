package tests;

import java.io.File;
import java.util.List;

import org.checkerframework.checker.handles.HandleChecker;
import org.checkerframework.framework.test.CheckerFrameworkPerDirectoryTest;
import org.junit.Ignore;
import org.junit.runners.Parameterized.Parameters;

/**
 * Test runner for tests of the Handle Checker.
 *
 * <p>Tests appear as Java files in the {@code tests/handles} folder. To add a new test case,
 * create a Java file in that directory. The file contains "// ::" comments to indicate expected
 * errors and warnings; see
 * https://github.com/typetools/checker-framework/blob/master/checker/tests/README .
 */
@Ignore("used for debugging only")
public class IsolatedHandleTest extends CheckerFrameworkPerDirectoryTest {

    public IsolatedHandleTest(List<File> testFiles) {
        super(
            testFiles,
            HandleChecker.class,
            "handles/isolated",
            "-Anomsgtext",
            "-Astubs=stubs/",
            "-nowarn",
            "-AfailOnEmptyInput=true"
        );
    }

    @Parameters
    public static String[] getTestDirs() {
        return new String[]{"handles/isolated"};
    }
}

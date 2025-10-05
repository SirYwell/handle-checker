import java.io.File;
import java.util.Collection;
import java.util.List;
import org.checkerframework.checker.handles.MethodHandleChecker;
import org.checkerframework.checker.handles.VarHandleChecker;
import org.checkerframework.framework.source.AggregateChecker;
import org.checkerframework.framework.source.SourceChecker;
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
public class HandleTest extends CheckerFrameworkPerDirectoryTest {

    @Ignore
    public static class CombinedChecker extends AggregateChecker {

        @Override
        protected Collection<Class<? extends SourceChecker>> getSupportedCheckers() {
            return List.of(MethodHandleChecker.class, VarHandleChecker.class);
        }
    }
    public HandleTest(List<File> testFiles) {
        super(
                testFiles,
                CombinedChecker.class,
                "handles",
                "-Anomsgtext",
                "-Astubs=stubs/",
                "-nowarn");
    }

    @Parameters
    public static String[] getTestDirs() {
        return new String[] {"handles"};
    }
}

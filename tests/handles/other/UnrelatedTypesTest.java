package other;

class UnrelatedTypesTest {

    void m0(String s) {
        m1(s);
    }

    <T> void m1(T t) {}
}

package org.checkerframework.checker.handles.util;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import com.sun.tools.javac.code.Flags;
import com.sun.tools.javac.comp.Attr;
import com.sun.tools.javac.model.JavacElements;
import com.sun.tools.javac.processing.JavacProcessingEnvironment;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.Pair;

import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.util.Elements;
import java.util.List;

public enum JavacSupport {
    ;

    public static void attribute(ProcessingEnvironment env, ClassTree classTree) {
        JCTree.JCClassDecl ct = (JCTree.JCClassDecl) classTree;
        if ((ct.sym.flags_field & Flags.UNATTRIBUTED) == 0) {
            return;
        }
        Context context = ((JavacProcessingEnvironment) env).getContext();
        Attr attr = Attr.instance(context);
        attr.attribClass(ct.pos(), ct.sym);
    }

    public record WithCU<T extends Tree>(CompilationUnitTree cu, T tree) {
    }

    public static WithCU<MethodTree> findMethod(Elements elements, ExecutableElement element) {
        Pair<? extends Tree, ? extends CompilationUnitTree> treeAndTopLevel
            = ((JavacElements) elements).getTreeAndTopLevel(element, null, null);
        return new WithCU<>(treeAndTopLevel.snd, (MethodTree) treeAndTopLevel.fst);
    }

    @SuppressWarnings("unchecked")
    public static void setMembers(ClassTree classTree, List<? extends Tree> members) {
        ((JCTree.JCClassDecl) classTree).defs = (com.sun.tools.javac.util.List<JCTree>) members;
    }
}

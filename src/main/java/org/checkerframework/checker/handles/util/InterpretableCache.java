package org.checkerframework.checker.handles.util;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import com.sun.source.util.Trees;
import org.checkerframework.javacutil.TreeUtils;

import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.util.Elements;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InterpretableCache {
    private final Map<ExecutableElement, InterpretableMethodState> interpretableMethods = new HashMap<>();
    private final Elements elements;
    private final Trees trees;

    public InterpretableCache(Elements elements, Trees trees) {
        this.elements = elements;
        this.trees = trees;
    }

    public InterpretableMethodState getOrCreate(ExecutableElement method) {
        InterpretableMethodState state = this.interpretableMethods.computeIfAbsent(method, this::create);
        if (state instanceof PresentMethodState(_, var ct, var members, _)) {
            JavacSupport.setMembers(ct, members);
        }
        return state;
    }

    public void store(MethodTree methodTree, ClassTree classTree, CompilationUnitTree compilationUnitTree) {
        this.interpretableMethods.put(
            TreeUtils.elementFromDeclaration(methodTree),
            new PresentMethodState(methodTree, classTree, classTree.getMembers(), compilationUnitTree)
        );
    }

    private InterpretableMethodState create(ExecutableElement method) {
        JavacSupport.WithCU<MethodTree> wcu = JavacSupport.findMethod(this.elements, method);
        ClassTree tree = this.trees.getTree(
            (TypeElement) TreeUtils.elementFromDeclaration(wcu.tree()).getEnclosingElement());
        return new PresentMethodState(wcu.tree(), tree, tree.getMembers(), wcu.cu());
    }

    public sealed interface InterpretableMethodState {
    }

    public record PresentMethodState(
        MethodTree methodTree,
        ClassTree classTree,
        List<? extends Tree> members,
        CompilationUnitTree compilationUnitTree
    ) implements InterpretableMethodState {

    }
}

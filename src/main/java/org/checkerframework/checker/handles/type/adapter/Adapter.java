package org.checkerframework.checker.handles.type.adapter;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.Type;

import java.util.List;
import java.util.stream.Stream;

public interface Adapter<T extends Type> {
    Adapter<SignatureType> SIGNATURE_TYPE_ADAPTER = new Adapter<>() {
        @Override
        public List<ClassType> typeList(final SignatureType type) {
            return type.parameterTypes();
        }

        @Override
        public ClassType type(final SignatureType type) {
            return type.returnType();
        }

        @Override
        public SignatureType construct(final List<ClassType> types, final ClassType type) {
            return new SignatureType(types, type);
        }

        @Override
        public SignatureType[] array(final int size) {
            return new SignatureType[size];
        }

        @Override
        public EvaluationResult<SignatureType> fail() {
            return IllegalResult.SIGNATURE;
        }

        @Override
        public EvaluationResult<SignatureType> normal(Stream<SignatureType> values) {
            return NormalResult.signature(values);
        }
    };

    Adapter<AccessorType> ACCESSOR_TYPE_ADAPTER = new Adapter<>() {
        @Override
        public List<ClassType> typeList(final AccessorType type) {
            return type.coordinateTypes();
        }

        @Override
        public ClassType type(final AccessorType type) {
            return type.variableType();
        }

        @Override
        public AccessorType construct(final List<ClassType> types, final ClassType type) {
            return new AccessorType(types, type, false);
        }

        @Override
        public AccessorType[] array(final int size) {
            return new AccessorType[size];
        }

        @Override
        public EvaluationResult<AccessorType> fail() {
            return IllegalResult.ACCESSOR;
        }

        @Override
        public EvaluationResult<AccessorType> normal(Stream<AccessorType> values) {
            return NormalResult.accessor(values);
        }
    };

    List<ClassType> typeList(T type);

    ClassType type(T type);

    T construct(List<ClassType> types, ClassType type);

    T[] array(int size);

    EvaluationResult<T> fail();

    EvaluationResult<T> normal(Stream<T> values);
}

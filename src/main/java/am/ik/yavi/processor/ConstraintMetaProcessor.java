/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.yavi.processor;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.RecordComponentElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.tools.Diagnostic;
import javax.tools.JavaFileObject;

import static am.ik.yavi.processor.ConstraintMetaTemplate.template;
import static javax.lang.model.element.ElementKind.CLASS;
import static javax.lang.model.element.ElementKind.METHOD;
import static javax.lang.model.element.ElementKind.PARAMETER;
import static javax.lang.model.type.TypeKind.BOOLEAN;
import static javax.lang.model.type.TypeKind.BYTE;
import static javax.lang.model.type.TypeKind.CHAR;
import static javax.lang.model.type.TypeKind.DOUBLE;
import static javax.lang.model.type.TypeKind.FLOAT;
import static javax.lang.model.type.TypeKind.INT;
import static javax.lang.model.type.TypeKind.LONG;
import static javax.lang.model.type.TypeKind.SHORT;

import org.jspecify.annotations.Nullable;

import am.ik.yavi.fn.Pair;
import am.ik.yavi.meta.ConstraintArguments;
import am.ik.yavi.meta.ConstraintTarget;
import am.ik.yavi.meta.ConstraintTargets;

/**
 * Annotation processor that generates constraint metadata classes from
 * {@link ConstraintTarget}, {@link ConstraintTargets} and {@link ConstraintArguments}.
 *
 * <p>
 * For a type {@code com.example.Foo} with {@link ConstraintTarget} members or a
 * {@link ConstraintTargets} annotation, the processor writes
 * {@code com.example._FooMeta}, with one {@link am.ik.yavi.meta.ConstraintMeta} constant
 * per target or discovered property. For {@link ConstraintArguments} on a constructor it
 * writes {@code _FooArgumentsMeta}, and on a method {@code bar} it writes
 * {@code _FooBarArgumentsMeta}. The generated sources are written to the annotation
 * processor output directory, for example {@code target/generated-sources/annotations}.
 *
 * <p>
 * The processor is registered in
 * {@code META-INF/services/javax.annotation.processing.Processor} and runs during
 * compilation. It produces sources only and has no effect at runtime.
 *
 * @since 0.4.0
 */
@SupportedAnnotationTypes({ "am.ik.yavi.meta.ConstraintTarget", "am.ik.yavi.meta.ConstraintTargets",
		"am.ik.yavi.meta.ConstraintArguments" })
public class ConstraintMetaProcessor extends AbstractProcessor {

	/**
	 * Creates a new processor. The annotation processing framework instantiates it
	 * through this constructor.
	 */
	public ConstraintMetaProcessor() {
	}

	/**
	 * Returns {@link SourceVersion#latest()}.
	 * @return the latest source version
	 */
	@Override
	public SourceVersion getSupportedSourceVersion() {
		return SourceVersion.latest();
	}

	/**
	 * Processes the {@link ConstraintTarget}, {@link ConstraintTargets} and
	 * {@link ConstraintArguments} annotations of this round and writes the metadata
	 * classes for the targets.
	 * @param annotations the annotation types to process
	 * @param roundEnv the environment for this round
	 * @return {@code true}, claiming all three annotation types
	 */
	@Override
	public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
		final Map<String, Map<String, MetaTarget>> targets = new LinkedHashMap<>();
		final Map<String, TypeElement> typeLevelTypes = new LinkedHashMap<>();
		final TypeElement constraintTargets = findAnnotation(annotations, ConstraintTargets.class.getName());
		if (constraintTargets != null) {
			this.collectConstraintTargets(constraintTargets, roundEnv, targets, typeLevelTypes);
		}
		final TypeElement constraintTarget = findAnnotation(annotations, ConstraintTarget.class.getName());
		if (constraintTarget != null) {
			this.collectConstraintTarget(constraintTarget, roundEnv, targets);
		}
		final TypeElement constraintArguments = findAnnotation(annotations, ConstraintArguments.class.getName());
		if (constraintArguments != null) {
			this.processConstraintArguments(constraintArguments, roundEnv);
		}
		typeLevelTypes.forEach((className, type) -> {
			final Map<String, MetaTarget> metas = targets.get(className);
			if (metas == null || metas.isEmpty()) {
				this.processingEnv.getMessager()
					.printMessage(Diagnostic.Kind.ERROR, "No constraint target is found in @ConstraintTargets type "
							+ className
							+ ". Declare a getter (getX(), isX(), or x()) or make the annotation processor that generates getters, such as Lombok, run before this processor.",
							type);
			}
		});
		targets.forEach(this::writeConstraintMetaFile);
		return true;
	}

	@Nullable private static TypeElement findAnnotation(Set<? extends TypeElement> annotations, String className) {
		for (TypeElement annotation : annotations) {
			if (annotation.getQualifiedName().contentEquals(className)) {
				return annotation;
			}
		}
		return null;
	}

	private void collectConstraintTargets(TypeElement annotation, RoundEnvironment roundEnv,
			Map<String, Map<String, MetaTarget>> targets, Map<String, TypeElement> typeLevelTypes) {
		for (Element element : roundEnv.getElementsAnnotatedWith(annotation)) {
			if (!(element instanceof TypeElement)) {
				continue;
			}
			final TypeElement type = (TypeElement) element;
			final String className = type.getQualifiedName().toString();
			typeLevelTypes.put(className, type);
			final Map<String, MetaTarget> metas = targets.computeIfAbsent(className, k -> new LinkedHashMap<>());
			final Set<String> fieldNames = new HashSet<>();
			for (Element enclosed : type.getEnclosedElements()) {
				if (enclosed.getKind() == ElementKind.FIELD && !enclosed.getModifiers().contains(Modifier.STATIC)) {
					fieldNames.add(enclosed.getSimpleName().toString());
				}
			}
			for (RecordComponentElement component : type.getRecordComponents()) {
				fieldNames.add(component.getSimpleName().toString());
			}
			final List<ExecutableElement> methods = new ArrayList<>();
			for (Element enclosed : type.getEnclosedElements()) {
				if (enclosed.getKind() == METHOD && isDiscoverableAccessor((ExecutableElement) enclosed)) {
					methods.add((ExecutableElement) enclosed);
				}
			}
			// Getter convention first; a field-named accessor only fills an absent
			// property.
			for (ExecutableElement method : methods) {
				final String name = method.getSimpleName().toString();
				if (fieldNames.contains(name)) {
					continue;
				}
				final String property = getterProperty(name, method.getReturnType());
				if (property != null) {
					metas.put(property, new MetaTarget(type(method.getReturnType()), name, false));
				}
			}
			for (ExecutableElement method : methods) {
				final String name = method.getSimpleName().toString();
				if (fieldNames.contains(name)) {
					metas.putIfAbsent(name, new MetaTarget(type(method.getReturnType()), name, false));
				}
			}
		}
	}

	private static boolean isDiscoverableAccessor(ExecutableElement method) {
		final Set<Modifier> modifiers = method.getModifiers();
		return !modifiers.contains(Modifier.STATIC) && !modifiers.contains(Modifier.PRIVATE)
				&& method.getParameters().isEmpty() && method.getTypeParameters().isEmpty()
				&& method.getReturnType().getKind() != TypeKind.VOID;
	}

	@Nullable private static String getterProperty(String methodName, TypeMirror returnType) {
		if (methodName.startsWith("get") && methodName.length() > 3) {
			return beanLowerCamel(methodName.substring(3));
		}
		if (methodName.startsWith("is") && methodName.length() > 2 && returnType.getKind() == BOOLEAN) {
			return beanLowerCamel(methodName.substring(2));
		}
		return null;
	}

	private void collectConstraintTarget(TypeElement annotation, RoundEnvironment roundEnv,
			Map<String, Map<String, MetaTarget>> targets) {
		for (Element element : roundEnv.getElementsAnnotatedWith(annotation)) {
			if (element instanceof ExecutableElement && !((ExecutableElement) element).getTypeParameters().isEmpty()) {
				continue;
			}
			final ConstraintTarget constraintTarget = element.getAnnotation(ConstraintTarget.class);
			final ElementKind kind = element.getKind();
			final String name = element.getSimpleName().toString();
			if (kind == METHOD) {
				final String className = enclosingElement(element).toString();
				final TypeMirror typeMirror = ((ExecutableElement) element).getReturnType();
				final String target = beanLowerCamel(
						constraintTarget.getter() ? name.replaceFirst("^" + getterPrefix(typeMirror), "") : name);
				targets.computeIfAbsent(className, k -> new LinkedHashMap<>())
					.put(target, new MetaTarget(type(typeMirror), name, constraintTarget.field()));
			}
			else if (kind == PARAMETER) {
				final String className = enclosingElement(enclosingElement(element)).toString();
				final TypeMirror typeMirror = element.asType();
				final String method = (constraintTarget.getter() ? getterPrefix(typeMirror) + beanUpperCamel(name)
						: name);
				targets.computeIfAbsent(className, k -> new LinkedHashMap<>())
					.put(name, new MetaTarget(type(typeMirror), method, constraintTarget.field()));
			}
		}
	}

	private static Element enclosingElement(Element element) {
		return Objects.requireNonNull(element.getEnclosingElement(), "element has no enclosing element");
	}

	private void processConstraintArguments(TypeElement typeElement, RoundEnvironment roundEnv) {
		final Set<? extends Element> elementsAnnotatedWith = roundEnv.getElementsAnnotatedWith(typeElement);

		for (Element element : elementsAnnotatedWith) {
			final List<Element> parameters = new ArrayList<>(((ExecutableElement) element).getParameters());
			String className = enclosingElement(element).toString();
			if (element.getKind() == METHOD) {
				parameters.add(0, element.getEnclosingElement());
				className = className + beanUpperCamel(element.getSimpleName().toString());
			}
			final String argumentsClass = "am.ik.yavi.arguments.Arguments" + parameters.size() + "<"
					+ parameters.stream().map(x -> type(x.asType())).collect(Collectors.joining(", ")) + ">";
			final Map<String, String> metas = new LinkedHashMap<>();
			for (int i = 0; i < parameters.size(); i++) {
				final Element parameter = parameters.get(i);
				final String name = parameter.getSimpleName().toString();
				metas.put(name, ConstraintMetaTemplate.templateArgument(argumentsClass, type(parameter.asType()),
						parameter.getKind() == CLASS ? beanLowerCamel(name) : name, i + 1));
			}
			this.writeMetaFile(className + "Arguments", metas);
		}
	}

	private void writeConstraintMetaFile(String className, Map<String, MetaTarget> metas) {
		final Map<String, String> constants = new LinkedHashMap<>();
		metas.forEach((property, meta) -> constants.put(property,
				template(className, meta.type(), property, meta.method(), meta.useField())));
		this.writeMetaFile(className, constants);
	}

	private void writeMetaFile(String className, Map<String, String> metas) {
		if (metas.isEmpty()) {
			return;
		}
		final Pair<String, String> pair = splitClassName(className);
		final String packageName = pair.first();
		final String simpleClassName = pair.second();
		final String metaSimpleClassName = "_" + simpleClassName.replace('.', '_') + "Meta";
		final String metaClassName = packageName + "." + metaSimpleClassName;
		try {
			final JavaFileObject builderFile = super.processingEnv.getFiler().createSourceFile(metaClassName);
			try (final PrintWriter out = new PrintWriter(builderFile.openWriter())) {

				if (!packageName.isEmpty()) {
					out.print("package ");
					out.print(packageName);
					out.println(";");
					out.println();
				}

				out.println("// Generated at " + OffsetDateTime.now());
				out.print("public class ");
				out.print(metaSimpleClassName);
				out.println(" {");
				metas.forEach((k, v) -> out.println("  " + v + ";"));
				out.println("}");
			}
		}
		catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	static Pair<String, String> splitClassName(String className) {
		String packageName = "";
		final int p = firstUpperPosition(className);
		if (p > 0) {
			packageName = className.substring(0, p - 1);
		}
		final String simpleClassName = className.substring(p);
		return new Pair<>(packageName, simpleClassName);
	}

	static int firstUpperPosition(String s) {
		final String lower = s.toLowerCase();
		for (int i = 0; i < s.length(); i++) {
			if (s.charAt(i) != lower.charAt(i)) {
				return i;
			}
		}
		return -1;
	}

	static String getterPrefix(TypeMirror type) {
		return type.getKind() == BOOLEAN ? "is" : "get";
	}

	static String type(final TypeMirror typeMirror) {
		final TypeKind kind = typeMirror.getKind();
		if (kind.isPrimitive()) {
			if (kind == BOOLEAN) {
				return Boolean.class.getName();
			}
			else if (kind == BYTE) {
				return Byte.class.getName();
			}
			else if (kind == SHORT) {
				return Short.class.getName();
			}
			else if (kind == INT) {
				return Integer.class.getName();
			}
			else if (kind == LONG) {
				return Long.class.getName();
			}
			else if (kind == CHAR) {
				return Character.class.getName();
			}
			else if (kind == FLOAT) {
				return Float.class.getName();
			}
			else if (kind == DOUBLE) {
				return Double.class.getName();
			}
		}
		return typeMirror.toString();
	}

	static String beanLowerCamel(String s) {
		if (s.length() >= 2) {
			final String firstTwo = s.substring(0, 2);
			if (firstTwo.equals(firstTwo.toUpperCase())) {
				return s;
			}
		}
		return s.substring(0, 1).toLowerCase() + s.substring(1);
	}

	static String beanUpperCamel(String s) {
		if (s.length() >= 2) {
			final String firstTwo = s.substring(0, 2);
			if (firstTwo.equals(firstTwo.toUpperCase())) {
				return s;
			}
		}
		return s.substring(0, 1).toUpperCase() + s.substring(1);
	}

	private record MetaTarget(String type, String method, boolean useField) {
	}

}

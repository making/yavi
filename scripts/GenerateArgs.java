import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Generates argument containers, validators and schema builders in
 * {@code am.ik.yavi.arguments} and {@code am.ik.yavi.builder}.
 *
 * <p>
 * Run from the repository root:
 *
 * <pre>
 * java scripts/GenerateArgs.java
 * ./mvnw -q spring-javaformat:apply
 * </pre>
 */
public class GenerateArgs {

	private static final int MAX_ARITY = 16;

	private static final String GENERATED_BY = "https://github.com/making/yavi/blob/develop/scripts/GenerateArgs.java";

	private static final Path SOURCE_ROOT = sourceRoot();

	private static Path sourceRoot() {
		String script = System.getProperty("jdk.launcher.sourcefile");
		Path repositoryRoot = script != null ? Path.of(script).toAbsolutePath().getParent().getParent()
				: Path.of("").toAbsolutePath();
		return repositoryRoot.resolve("src/main/java/am/ik/yavi");
	}

	public static void main(String[] args) throws IOException {
		generateArguments();
		generateArgumentsValidatorBuilder();
		generateArgumentValidators();
		generateDefaultArgumentValidators();
		generateSplittingAndCombining();
		generateArgumentsValidatorsFactory();
		generateBuilders();
	}

	private static void generateArguments() throws IOException {
		for (int i = 1; i <= MAX_ARITY; i++) {
			int arity = i;
			String className = "Arguments" + i;
			String aTypes = join(1, i, j -> "A" + j);
			String constructorParameters = join(1, i, j -> "@Nullable A" + j + " arg" + j);
			String patternVariables = join(1, i, j -> "var arg" + j);
			String functionParameters = join(1, i, j -> "? super A" + j);
			String mapArguments = join(1, i, j -> "arg" + j);
			String typeParameterDocs = joinLines(1, i,
					j -> "\n * @param <A" + j + "> the type of the argument at position " + j);
			String componentDocs = joinLines(1, i,
					j -> "\n * @param arg" + j + " the argument at position " + j + ", possibly {@code null}");

			StringBuilder firstMethods = new StringBuilder();
			for (int j = 1; j < i; j++) {
				String firstTypes = join(1, j, k -> "A" + k);
				String firstArguments = join(1, j, k -> "arg" + k);
				firstMethods.append(tpl("""
						\t/**
						\t * Returns a new {@link Arguments${j}} containing the arguments at positions 1 to
						\t * ${j} of this container.
						\t *
						\t * <p>
						\t * The returned container holds the same argument values; no validation is performed.
						\t *
						\t * @return an Arguments${j} instance with arguments from arg1 to arg${j}
						\t * @since 0.16.0
						\t */
						\tpublic Arguments${j}<${types}> first${j}() {
						\t\treturn new Arguments${j}<>(${arguments});
						\t}

						""", "j", j, "types", firstTypes, "arguments", firstArguments));
			}

			StringBuilder lastMethods = new StringBuilder();
			for (int j = 1; j < i; j++) {
				int startPosition = i - j + 1;
				String lastTypes = join(startPosition, i, k -> "A" + k);
				String lastArguments = join(startPosition, i, k -> "arg" + k);
				lastMethods.append(tpl("""
						\t/**
						\t * Returns a new {@link Arguments${j}} containing the arguments at positions
						\t * ${start} to ${i} of this container.
						\t *
						\t * <p>
						\t * The returned container holds the same argument values; no validation is performed.
						\t *
						\t * @return an Arguments${j} instance with arguments from arg${start} to arg${i}
						\t * @since 0.16.0
						\t */
						\tpublic Arguments${j}<${types}> last${j}() {
						\t\treturn new Arguments${j}<>(${arguments});
						\t}

						""", "j", j, "start", startPosition, "i", i, "types", lastTypes, "arguments", lastArguments));
			}

			String appendMethod = "";
			String prependMethod = "";
			if (i < MAX_ARITY) {
				int nextSize = i + 1;
				String thisArguments = join(1, i, j -> "this.arg" + j);
				appendMethod = tpl("""

						\t/**
						\t * Returns a new {@link Arguments${next}} with the given argument appended after
						\t * the existing arguments.
						\t *
						\t * <p>
						\t * The existing argument values are copied by reference; no validation is performed.
						\t *
						\t * @param <B> the type of the argument to append
						\t * @param arg the argument to append, possibly {@code null}
						\t * @return a new Arguments${next} instance with the additional argument
						\t * @since 0.16.0
						\t */
						\tpublic <B> Arguments${next}<${types}, B> append(@Nullable B arg) {
						\t\treturn new Arguments${next}<>(${arguments}, arg);
						\t}

						""", "next", nextSize, "types", aTypes, "arguments", thisArguments);
				prependMethod = tpl("""

						\t/**
						\t * Returns a new {@link Arguments${next}} with the given argument prepended before
						\t * the existing arguments.
						\t *
						\t * <p>
						\t * The existing argument values are copied by reference; no validation is performed.
						\t *
						\t * @param <B> the type of the argument to prepend
						\t * @param arg the argument to prepend, possibly {@code null}
						\t * @return a new Arguments${next} instance with the additional argument
						\t * @since 0.16.0
						\t */
						\tpublic <B> Arguments${next}<B, ${types}> prepend(@Nullable B arg) {
						\t\treturn new Arguments${next}<>(arg, ${arguments});
						\t}

						""", "next", nextSize, "types", aTypes, "arguments", thisArguments);
			}

			String reverseMethod = "";
			if (i > 1) {
				String reverseTypes = join(1, i, j -> "A" + (arity - j + 1));
				String reverseArguments = join(1, i, j -> "arg" + (arity - j + 1));
				reverseMethod = tpl("""

						\t/**
						\t * Returns a new {@link Arguments${i}} with the arguments in reverse order.
						\t *
						\t * <p>
						\t * The argument values are copied by reference; no validation is performed.
						\t *
						\t * @return an Arguments${i} instance with arguments in reverse order
						\t * @since 0.16.0
						\t */
						\tpublic Arguments${i}<${types}> reverse() {
						\t\treturn new Arguments${i}<>(${arguments});
						\t}

						""", "i", i, "types", reverseTypes, "arguments", reverseArguments);
			}

			String content = tpl("""
					/*
					 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
					 * SPDX-License-Identifier: Apache-2.0
					 */
					package am.ik.yavi.arguments;

					import am.ik.yavi.fn.Function${i};
					import org.jspecify.annotations.Nullable;

					/**
					 * An immutable container of ${i} argument${suffix}.
					 *
					 * <p>
					 * Instances are created with {@link Arguments#of} or with the constructor. The
					 * {@code wrap()} and {@code unwrap(...)} methods of {@link Arguments${i}Validator}
					 * convert between validating the arguments individually and validating this container
					 * as a single value. This record only stores, compares and maps the argument values; it
					 * performs no validation, and an argument may be {@code null}.
					 *
					 * <p>
					 * As a record it is deconstructed by a record pattern, for example in a {@code switch}
					 * over a {@link am.ik.yavi.core.Validated}: <pre>{@code
					 * case Validated.Valid(${class}(${patternVariables})) -> ...
					 * }</pre>
					 *
					 * <p>
					 * The {@code first*}, {@code last*}, {@code append}, {@code prepend} and
					 * {@code reverse} methods derive another container from the same argument values.
					 *
					 * Generated by ${generatedBy}${typeParameterDocs}${componentDocs}
					 * @since 0.3.0
					 */
					public record ${class}<${aTypes}>(${constructorParameters}) {

						/**
						 * Applies the given function to every argument contained in this container and
						 * returns its result.
						 *
						 * <p>
						 * No validation is performed and the arguments are passed as they are. An argument
						 * that is {@code null} is passed as {@code null}, so the function must accept
						 * {@code null} for every argument that has not been validated to be present, for
						 * example with {@code notNull()}.
						 *
						 * @param <X> the type of the result
						 * @param mapper the function to apply to the arguments
						 * @return the result of applying the mapper function to the arguments
						 */
						// A raw argument may be null, and the function is trusted to take it: its
						// parameters are not @Nullable so that ArgumentsValidatorBuilder.of(User::new)
						// compiles. Yavi.schema() gives the validated values with their types instead.
						@SuppressWarnings("NullAway")
						public <X extends @Nullable Object> X map(Function${i}<${functionParameters}, ? extends X> mapper) {
							return mapper.apply(${mapArguments});
						}${firstMethods}${lastMethods}${appendMethod}${prependMethod}${reverseMethod}
					}
					""", "i", i, "suffix", i == 1 ? "" : "s", "class", className, "patternVariables",
					patternVariables, "generatedBy", GENERATED_BY, "typeParameterDocs", typeParameterDocs,
					"componentDocs", componentDocs, "aTypes", aTypes, "constructorParameters", constructorParameters,
					"functionParameters", functionParameters, "mapArguments", mapArguments, "firstMethods", firstMethods, "lastMethods",
					lastMethods, "appendMethod", appendMethod, "prependMethod", prependMethod, "reverseMethod",
					reverseMethod);
			write("arguments/" + className + ".java", content);
		}
	}

	private static void generateArgumentsValidatorBuilder() throws IOException {
		StringBuilder imports = new StringBuilder();
		for (int i = 1; i <= MAX_ARITY; i++) {
			imports.append("import am.ik.yavi.arguments.Arguments").append(i).append(";\n");
			imports.append("import am.ik.yavi.arguments.Arguments").append(i).append("Validator;\n");
		}
		for (int i = 1; i <= MAX_ARITY; i++) {
			imports.append("import am.ik.yavi.arguments.DefaultArguments").append(i).append("Validator;\n");
		}
		for (int i = 1; i <= MAX_ARITY; i++) {
			imports.append("import am.ik.yavi.fn.Function").append(i).append(";\n");
		}

		StringBuilder ofMethods = new StringBuilder();
		for (int i = 1; i <= MAX_ARITY; i++) {
			String aTypes = join(1, i, j -> "A" + j);
			String aParameterDocs = joinLines(1, i, j -> j == 1 ? "\t * @param <A1> type of the first argument"
					: "\t * @param <A" + j + "> type of argument at position " + j);
			String superArguments = join(1, i, j -> "? super A" + j);
			ofMethods.append(tpl("""
					\t/**
					\t * Returns a builder for a validator that validates the arguments and maps them to
					\t * the result with the given function.
					\t *
					\t * <p>
					\t * The function is applied only after all arguments have been validated.
					${aParameterDocs}
					\t * @param <X> type of the validated result
					\t * @param mapper function that creates the result from the validated arguments; must
					\t * not be {@code null}
					\t * @return a new builder
					\t * @throws NullPointerException if {@code mapper} is {@code null}
					\t * @since 0.3.0
					\t */
					\tpublic static <${aTypes}, X> Arguments${i}ValidatorBuilder<${aTypes}, X> of(Function${i}<${superArguments}, ? extends X> mapper) {
					\t\treturn new Arguments${i}ValidatorBuilder<>(mapper);
					\t}

					""", "i", i, "aTypes", aTypes, "aParameterDocs", aParameterDocs, "superArguments",
					superArguments));
		}

		StringBuilder builders = new StringBuilder();
		for (int i = 1; i <= MAX_ARITY; i++) {
			String className = "Arguments" + i + "ValidatorBuilder";
			String aTypes = join(1, i, j -> "A" + j);
			String superArguments = join(1, i, j -> "? super A" + j);
			String arguments = "Arguments" + i + "<" + aTypes + ">";
			String aParameterDocs = joinLines(1, i, j -> j == 1 ? "\t * @param <A1> type of the first argument"
					: "\t * @param <A" + j + "> type of argument at position " + j);
			builders.append(tpl("""
					\t/**
					\t * Builds an {@link Arguments${i}Validator} that validates the arguments and maps
					\t * them to the result with the function given to
					\t * {@link ArgumentsValidatorBuilder#of}.
					${aParameterDocs}
					\t * @param <X> type of the validated result
					\t * @since 0.3.0
					\t */
					\tpublic static final class ${className}<${aTypes}, X> {
					\t\tprivate final Function${i}<${superArguments}, ? extends X> mapper;
					\t\tprivate ValidatorBuilder<${arguments}> builder = ValidatorBuilder.of();

					\t\t/**
					\t\t * Creates a builder that maps the validated arguments with the given function.
					\t\t * @param mapper function that creates the result from the validated arguments;
					\t\t * must not be {@code null}
					\t\t * @throws NullPointerException if {@code mapper} is {@code null}
					\t\t * @since 0.3.0
					\t\t */
					\t\tpublic ${className}(Function${i}<${superArguments}, ? extends X> mapper) {
					\t\t\tthis.mapper = Objects.requireNonNull(mapper, "'mapper' must not be null.");
					\t\t}

					\t\t/**
					\t\t * Sets the validation rules of the arguments with the given function that
					\t\t * configures a new {@link ValidatorBuilder} for {@link Arguments${i}}.
					\t\t *
					\t\t * <p>
					\t\t * Calling this method replaces any rules set previously.
					\t\t * @param definition function that configures the validator builder; must not be
					\t\t * {@code null}
					\t\t * @return this builder
					\t\t * @throws NullPointerException if {@code definition} is {@code null}
					\t\t * @since 0.3.0
					\t\t */
					\t\tpublic ${className}<${aTypes}, X> builder(
					\t\t\t\tFunction<? super ValidatorBuilder<${arguments}>, ? extends ValidatorBuilder<${arguments}>> definition) {
					\t\t\tthis.builder = definition.apply(ValidatorBuilder.of());
					\t\t\treturn this;
					\t\t}

					\t\t/**
					\t\t * Builds the validator from the configured rules and the mapper. If no rules
					\t\t * were set with {@link #builder}, the validator has no constraints and only
					\t\t * maps the arguments.
					\t\t * @return a new arguments validator
					\t\t * @since 0.3.0
					\t\t */
					\t\tpublic Arguments${i}Validator<${aTypes}, X> build() {
					\t\t\treturn new DefaultArguments${i}Validator<>(this.builder.build(), this.mapper);
					\t\t}
					\t}

					""", "i", i, "className", className, "aTypes", aTypes, "aParameterDocs", aParameterDocs,
					"superArguments", superArguments, "arguments", arguments));
		}

		String content = tpl("""
				/*
				 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
				 * SPDX-License-Identifier: Apache-2.0
				 */
				package am.ik.yavi.builder;

				${imports}
				import java.util.Objects;
				import java.util.function.Function;

				/**
				 * Builds arguments validators that validate a fixed number of arguments and map them to
				 * a result.
				 *
				 * <p>
				 * {@link #of} takes the function that creates the result (typically a constructor or a
				 * method reference) and returns the builder for the matching number of arguments. The
				 * validation rules are then added with the {@link ValidatorBuilder} of the wrapped
				 * arguments object. For example: <pre>{@code
				 * Arguments3Validator<String, String, Integer, User> validator = ArgumentsValidatorBuilder
				 *     .of(User::new)
				 *     .builder(b -> b._string(Arguments3::arg1, "name", c -> c.notNull())
				 *         ._string(Arguments3::arg2, "email", c -> c.email())
				 *         ._integer(Arguments3::arg3, "age", c -> c.notNull()))
				 *     .build();
				 * }</pre>
				 *
				 * <p>
				 * The built validator validates all arguments and reports a violation for each invalid
				 * argument. The mapper is applied only when no violation exists.
				 *
				 * <p>
				 * The rules validate the raw arguments, so an argument is {@code null} unless a rule
				 * such as {@code notNull()} rejects it, and the mapper is trusted to take it: a nullness
				 * checker cannot tell from the rules which parameter of the mapper may be {@code null}.
				 * The builders returned by {@code Yavi.schema()} do tell it: an argument is required
				 * there, and {@code nullable()} changes the type of its validated value.
				 *
				 * <p>
				 * The source of this class is generated by
				 * ${generatedBy}
				 *
				 * @since 0.3.0
				 */
				public final class ArgumentsValidatorBuilder {

					/**
					 * Creates a new builder.
					 *
					 * <p>
					 * Builders are normally obtained with the static {@link #of} methods.
					 * @since 0.3.0
					 */
					public ArgumentsValidatorBuilder() {
					}
				${ofMethods}
				${builders}}

				""", "imports", imports.toString(), "generatedBy", GENERATED_BY, "ofMethods", ofMethods.toString(),
				"builders", builders.toString());
		write("builder/ArgumentsValidatorBuilder.java", content);
	}

	private static void generateArgumentValidators() throws IOException {
		for (int i = 1; i <= MAX_ARITY; i++) {
			String className = "Arguments" + i + "Validator";
			String aTypes = join(1, i, j -> "A" + j);
			String arguments = "Arguments" + i + "<" + join(1, i, j -> "? extends A" + j) + ">";
			String wrapArguments = "Arguments" + i + "<" + aTypes + ">";
			String args = join(1, i, j -> "@Nullable A" + j + " a" + j);
			String argNames = join(1, i, j -> "a" + j);
			String suffix = i == 1 ? "" : "s";
			String nonNullArgsArguments = join(1, i, j -> "nonNullArgs.arg" + j + "()");
			String argsFromArguments = join(1, i, j -> "args.arg" + j + "()");
			String override = i == 1 ? "\n\t@Override" : "";

			String imports;
			if (i == 1) {
				imports = """
						import java.util.Collection;
						import java.util.List;
						import java.util.Locale;
						import java.util.Objects;
						import java.util.Optional;
						import java.util.Set;
						import java.util.function.Function;
						import java.util.function.Predicate;
						import java.util.function.Supplier;

						import am.ik.yavi.core.ConstraintContext;
						import am.ik.yavi.core.InputReader;
						import am.ik.yavi.core.TargetConstraints;
						import am.ik.yavi.core.Validatable;
						import am.ik.yavi.core.Validated;
						import am.ik.yavi.core.ValueDescription;
						import am.ik.yavi.core.ValueValidator;
						import am.ik.yavi.core.ViolationMessage;
						import org.jspecify.annotations.NonNull;
						import org.jspecify.annotations.Nullable;
						""";
			}
			else {
				imports = """
						import java.util.Locale;
						import java.util.Objects;
						import java.util.function.Function;
						import java.util.function.Predicate;
						import java.util.function.Supplier;

						import am.ik.yavi.core.ConstraintContext;
						import am.ik.yavi.core.ConstraintGroup;
						import am.ik.yavi.core.ConstraintViolationsException;
						import am.ik.yavi.core.TargetConstraints;
						import am.ik.yavi.core.Validated;
						import am.ik.yavi.core.ValueDescription;
						import am.ik.yavi.core.ValueValidator;
						import am.ik.yavi.core.ViolationMessage;
						import org.jspecify.annotations.NonNull;
						import org.jspecify.annotations.Nullable;
						""";
			}

			String classDeclaration;
			if (i == 1) {
				classDeclaration = tpl("""
						public interface Arguments1Validator<A1, X extends @Nullable Object> extends ValueValidator<A1, X> {

							/**
							 * Returns an {@link Arguments1Validator} that validates the argument with the given
							 * {@link Validatable} and returns the validated object.
							 *
							 * @param validator the core validator
							 * @param <X> the type of the object to validate
							 * @return an arguments1 validator for the given validatable
							 * @since 0.8.0
							 */
							static <X> Arguments1Validator<X, X> from(Validatable<X> validator) {
								return Arguments1Validator.from(validator.applicative());
							}

							/**
							 * Returns an {@link Arguments1Validator} that delegates to the given
							 * {@link ValueValidator} and keeps its description.
							 *
							 * @param valueValidator the value validator to delegate to
							 * @param <A1> the type of the argument
							 * @param <X> the type of the value produced on success
							 * @return an arguments1 validator for the given value validator
							 * @since 0.8.0
							 */
							static <A1, X extends @Nullable Object> Arguments1Validator<A1, X> from(ValueValidator<A1, X> valueValidator) {
								return new Arguments1Validator<A1, X>() {
									@Override
									public Validated<X> validate(@Nullable A1 a1, Locale locale, ConstraintContext constraintContext) {
										return valueValidator.validate(a1, locale, constraintContext);
									}

									@Override
									public ValueDescription description() {
										return valueValidator.description();
									}

									@Override
									public <N> ValueValidator<N, X> readingWith(InputReader<N> reader) {
										return valueValidator.readingWith(reader);
									}

									@Override
									public Arguments1Validator<A1, X> preprocess(Function<? super A1, ? extends @Nullable A1> transform) {
										return Arguments1Validator.from(valueValidator.preprocess(transform));
									}

									@Override
									public Arguments1Validator<A1, X> named(String name) {
										return Arguments1Validator.from(valueValidator.named(name));
									}
								};
							}

							/**
							 * Returns an {@link Arguments1Validator} that takes the argument directly instead of
							 * an {@link Arguments1} container.
							 *
							 * <p>
							 * The returned validator wraps the argument with {@link Arguments#of} before
							 * delegating to the given validator.
							 *
							 * @param validator a validator for {@code Arguments1<A1>}
							 * @param <A1> the type of the argument
							 * @param <X> the type of the value produced on success
							 * @return arguments1 validator that takes an A1 directly
							 * @since 0.16.0
							 */
							static <A1, X extends @Nullable Object> Arguments1Validator<A1, X> unwrap(Arguments1Validator<Arguments1<A1>, X> validator) {
								return new Arguments1Validator<A1, X>() {
									@Override
									public Validated<X> validate(@Nullable A1 a1, Locale locale, ConstraintContext constraintContext) {
										return validator.validate(Arguments.of(a1), locale, constraintContext);
									}

									@Override
									public Arguments1Validator<A1, Supplier<X>> lazy() {
										return Arguments1Validator.unwrap(validator.lazy());
									}

									@Override
									public ValueDescription description() {
										return validator.description();
									}
								};
							}
						""");
			}
			else {
				String parameterDocs = joinLines(1, i, j -> "\t * @param <A" + j + "> the type of the argument at position " + j);
				classDeclaration = tpl("""
						public interface Arguments${i}Validator<${aTypes}, X extends @Nullable Object> {

							/**
							 * Returns an {@link Arguments${i}Validator} that takes the arguments directly
							 * instead of an {@link Arguments${i}} container.
							 *
							 * <p>
							 * The returned validator wraps the arguments with {@link Arguments#of} before
							 * delegating to the given validator.
							 *
							 * @param validator a validator for {@code Arguments${i}} and its argument types
							${parameterDocs}
							 * @param <X> the type of the value produced on success
							 * @return arguments${i} validator that takes arguments directly
							 * @since 0.16.0
							 */
							static <${aTypes}, X extends @Nullable Object> Arguments${i}Validator<${aTypes}, X> unwrap(
									Arguments1Validator<${wrapArguments}, X> validator) {
								return ArgumentsValidators.derived((${argNames}, locale, constraintContext) -> validator.validate(Arguments.of(${argNames}), locale, constraintContext),
										() -> Arguments${i}Validator.unwrap(validator.lazy()), validator::description);
							}
						""", "i", i, "aTypes", aTypes, "parameterDocs", parameterDocs, "wrapArguments", wrapArguments,
						"argNames", argNames);
			}

			String validateMethod;
			if (i == 1) {
				validateMethod = """
						/**
						 * Validates the argument and returns the validated value or the accumulated
						 * violations.
						 *
						 * @param a1 the argument to validate, possibly {@code null}
						 * @param locale the locale targeted for the violation messages
						 * @param constraintContext constraint context used by conditional constraints
						 * @return the validated value or the constraint violations
						 */
						@Override
						Validated<X> validate(@Nullable A1 a1,
								Locale locale, ConstraintContext constraintContext);
						""";
			}
			else {
				String parameterDocs = joinLines(1, i, j -> "\t * @param a" + j + " the argument at position " + j + ", possibly {@code null}");
				validateMethod = tpl("""
						/**
						 * Validates the arguments and returns the validated value or the accumulated
						 * violations.
						 *
						${parameterDocs}
						 * @param locale the locale targeted for the violation messages
						 * @param constraintContext constraint context used by conditional constraints
						 * @return the validated value or the constraint violations
						 */
						Validated<X> validate(${args},
								Locale locale, ConstraintContext constraintContext);
						""", "parameterDocs", parameterDocs, "args", args);
			}

			String untypedMap = i == 1 ? """
					@Override
					public <N> ValueValidator<N, X2> readingWith(InputReader<N> reader) {
						return Arguments1Validator.this.readingWith(reader).map(mapper);
					}

					@Override
					public Arguments1Validator<A1, X2> preprocess(Function<? super A1, ? extends @Nullable A1> transform) {
						return Arguments1Validator.this.preprocess(transform).map(mapper);
					}

					@Override
					public Arguments1Validator<A1, X2> named(String name) {
						return Arguments1Validator.this.named(name).map(mapper);
					}
					""" : "";
			String untypedAndThen = i == 1 ? """
					@Override
					public <N> ValueValidator<N, X2> readingWith(InputReader<N> reader) {
						return Arguments1Validator.this.readingWith(reader).andThen(validator);
					}

					@Override
					public Arguments1Validator<A1, X2> preprocess(Function<? super A1, ? extends @Nullable A1> transform) {
						return Arguments1Validator.this.preprocess(transform).andThen(validator);
					}

					@Override
					public Arguments1Validator<A1, X2> named(String name) {
						return Arguments1Validator.this.named(name).andThen(validator.named(name));
					}
					""" : "";
			String untypedDescribedAs = i == 1 ? """
					@Override
					public <N> ValueValidator<N, X> readingWith(InputReader<N> reader) {
						return Arguments1Validator.this.readingWith(reader).describedAs(description);
					}

					@Override
					public Arguments1Validator<A1, X> preprocess(Function<? super A1, ? extends @Nullable A1> transform) {
						return Arguments1Validator.this.preprocess(transform).describedAs(description);
					}

					@Override
					public Arguments1Validator<A1, X> named(String name) {
						return Arguments1Validator.this.named(name).describedAs(description.named(name));
					}
					""" : "";

			String mapBody;
			if (i == 1) {
				mapBody = tpl("""
							return new Arguments1Validator<A1, X2>() {
								@Override
								public Validated<X2> validate(@Nullable A1 a1, Locale locale, ConstraintContext constraintContext) {
									return Arguments1Validator.this.validate(a1, locale, constraintContext).map(mapper);
								}

								@Override
								public Arguments1Validator<A1, Supplier<X2>> lazy() {
									return Arguments1Validator.this.lazy()
										.map((Function<Supplier<X>, Supplier<X2>>) xSupplier -> () -> mapper.apply(xSupplier.get()));
								}

								@Override
								public ValueDescription description() {
									return Arguments1Validator.this.description();
								}
						${untypedMap}		};
						""", "untypedMap", untypedMap);
			}
			else {
				mapBody = tpl("""
							return ArgumentsValidators.derived((${argNames}, locale, constraintContext) -> this.validate(${argNames}, locale, constraintContext).map(mapper),
									() -> this.lazy()
										.map((Function<Supplier<X>, Supplier<X2>>) xSupplier -> () -> mapper.apply(xSupplier.get())),
									this::description);
						""", "argNames", argNames);
			}

			String andThenBody;
			if (i == 1) {
				andThenBody = tpl("""
							return new Arguments1Validator<A1, X2>() {
								@Override
								public Validated<X2> validate(@Nullable A1 a1, Locale locale, ConstraintContext constraintContext) {
									return Arguments1Validator.this.validate(a1, locale, constraintContext)
										.flatMap(v -> validator.validate(v, locale, constraintContext).localizedWith(locale));
								}

								@Override
								public Arguments1Validator<A1, Supplier<X2>> lazy() {
									return Arguments1Validator.this.lazy().andThen((xSupplier, locale, constraintContext) -> validator
										.validate(Objects.requireNonNull(xSupplier).get(), locale, constraintContext)
										.map(x2 -> () -> x2));
								}

								@Override
								public ValueDescription description() {
									return Arguments1Validator.this.description();
								}
						${untypedAndThen}		};
						""", "untypedAndThen", untypedAndThen);
			}
			else {
				andThenBody = tpl("""
							return ArgumentsValidators.derived((${argNames}, locale, constraintContext) -> this.validate(${argNames}, locale, constraintContext)
										.flatMap(v -> validator.validate(v, locale, constraintContext).localizedWith(locale)),
									() -> this.lazy().andThen((xSupplier, locale, constraintContext) -> validator
										.validate(Objects.requireNonNull(xSupplier).get(), locale, constraintContext)
										.map(x2 -> () -> x2)),
									this::description);
						""", "argNames", argNames);
			}

			String composeDoc = i == 1 ? """
					 * The {@linkplain #description() description} of the new validator is unknown
					 * because the input changes.
					""" : """
					 * The new validator keeps the {@linkplain #description() description} of this
					 * validator: its input is the object that provides the arguments.
					""";
			String composeBody;
			if (i == 1) {
				composeBody = """
						@Override
						default <A extends @Nullable Object> Arguments1Validator<A, X> compose(Function<@Nullable A, ? extends @Nullable A1> mapper) {
							return new Arguments1Validator<A, X>() {
								@Override
								public Validated<X> validate(@Nullable A a, Locale locale, ConstraintContext constraintContext) {
									return Arguments1Validator.this.validate(mapper.apply(a), locale, constraintContext);
								}

								@Override
								public Arguments1Validator<A, Supplier<X>> lazy() {
									return Arguments1Validator.this.lazy().compose(mapper);
								}
							};
						}
						""";
			}
			else {
				composeBody = tpl("""
						default <A extends @Nullable Object> Arguments1Validator<A, X> compose(
								Function<@Nullable A, ? extends @Nullable ${arguments}> mapper) {
							return new Arguments1Validator<A, X>() {
								@Override
								public Validated<X> validate(@Nullable A a, Locale locale, ConstraintContext constraintContext) {
									final ${arguments} args = mapper.apply(a);
									return ${class}.this.validate(${argsFromArguments}, locale, constraintContext);
								}

								@Override
								public Arguments1Validator<A, Supplier<X>> lazy() {
									return ${class}.this.lazy().compose(mapper);
								}

								@Override
								public ValueDescription description() {
									return ${class}.this.description();
								}
							};
						}
						""", "arguments", arguments, "class", className, "argsFromArguments", argsFromArguments);
			}

			String descriptionMethod = i != 1 ? """
					/**
					 * Returns a description of the arguments that this validator expects.
					 *
					 * <p>
					 * A validator created by an {@code ArgumentsNValidatorBuilder} is described as
					 * {@link ValueDescription.Properties} with one property per argument. The default
					 * implementation returns {@link ValueDescription.Unknown}. {@link #map},
					 * {@link #andThen(ValueValidator)}, {@link #constraintOnTarget}, {@link #wrap} and
					 * {@link #compose} keep the description.
					 *
					 * @return the description of the arguments
					 * @since 0.18.0
					 * @see #describedAs(ValueDescription)
					 */
					default ValueDescription description() {
						return new ValueDescription.Unknown();
					}

					""" : "";

			String describedAsBody;
			if (i == 1) {
				describedAsBody = tpl("""
							return new Arguments1Validator<A1, X>() {
								@Override
								public Validated<X> validate(${args}, Locale locale, ConstraintContext constraintContext) {
									return Arguments1Validator.this.validate(a1, locale, constraintContext);
								}

								@Override
								public Arguments1Validator<A1, Supplier<X>> lazy() {
									return Arguments1Validator.this.lazy().describedAs(description);
								}

								@Override
								public ValueDescription description() {
									return description;
								}
						${untypedDescribedAs}		};
						""", "args", args, "untypedDescribedAs", untypedDescribedAs);
			}
			else {
				describedAsBody = "		return ArgumentsValidators.derived(this, () -> this.lazy().describedAs(description), () -> description);\n";
			}

			String preprocessAndNamed = i == 1 ? """
					/**
					 * Returns a validator that applies the given function to an argument other than
					 * {@code null} and validates the result with this validator, as
					 * {@link ValueValidator#preprocess(Function)} states. The description is kept.
					 *
					 * @param transform the function applied to an argument other than {@code null}
					 * @return a validator that transforms its argument first
					 * @since 0.18.0
					 */
					@Override
					default Arguments1Validator<A1, X> preprocess(Function<? super A1, ? extends @Nullable A1> transform) {
						return new Arguments1Validator<A1, X>() {
							@Override
							public Validated<X> validate(@Nullable A1 a1, Locale locale, ConstraintContext constraintContext) {
								return Arguments1Validator.this.validate(a1 == null ? null : transform.apply(a1), locale,
										constraintContext);
							}

							@Override
							public Arguments1Validator<A1, Supplier<X>> lazy() {
								return Arguments1Validator.this.lazy().preprocess(transform);
							}

							@Override
							public ValueDescription description() {
								return Arguments1Validator.this.description();
							}

							@Override
							public Arguments1Validator<A1, X> named(String name) {
								return Arguments1Validator.this.named(name).preprocess(transform);
							}
						};
					}

					/**
					 * Returns a validator that reports the violations of the validated argument under
					 * the given name, as {@link ValueValidator#named(String)} states.
					 *
					 * @param name the name under which the violations of the argument are reported
					 * @return a validator of the argument under the given name
					 * @since 0.18.0
					 */
					@Override
					default Arguments1Validator<A1, X> named(String name) {
						return Arguments1Validator.from(ValueValidator.super.named(name));
					}
					""" : "";

			String validateConvenienceMethods = "";
			if (i != 1) {
				String parameterDocs = joinLines(1, i, j -> "\t * @param a" + j + " the argument at position " + j + ", possibly {@code null}");
				validateConvenienceMethods = tpl("""

						/**
						 * Validates the arguments with the default locale and
						 * {@link ConstraintGroup#DEFAULT}.
						 *
						${parameterDocs}
						 * @return the validated value or the constraint violations
						 */
						default Validated<X> validate(${args}) {
							return this.validate(${argNames}, Locale.getDefault(), ConstraintGroup.DEFAULT);
						}

						/**
						 * Validates the arguments with the given constraint context and the default locale.
						 *
						${parameterDocs}
						 * @param constraintContext constraint context used by conditional constraints
						 * @return the validated value or the constraint violations
						 */
						default Validated<X> validate(${args}, ConstraintContext constraintContext) {
							return this.validate(${argNames}, Locale.getDefault(), constraintContext);
						}

						/**
						 * Validates the arguments with the given locale and
						 * {@link ConstraintGroup#DEFAULT}.
						 *
						${parameterDocs}
						 * @param locale the locale targeted for the violation messages
						 * @return the validated value or the constraint violations
						 */
						default Validated<X> validate(${args}, Locale locale) {
							return this.validate(${argNames}, locale, ConstraintGroup.DEFAULT);
						}

						/**
						 * Validates the arguments with the default locale and
						 * {@link ConstraintGroup#DEFAULT} and returns the validated value.
						 *
						${parameterDocs}
						 * @return the validated value
						 * @throws ConstraintViolationsException if validation fails
						 */
						default X validated(${args}) throws ConstraintViolationsException {
							return this.validate(${argNames}).orElseThrow(ConstraintViolationsException::new);
						}

						/**
						 * Validates the arguments with the given constraint context and the default locale
						 * and returns the validated value.
						 *
						${parameterDocs}
						 * @param constraintContext constraint context used by conditional constraints
						 * @return the validated value
						 * @throws ConstraintViolationsException if validation fails
						 */
						default X validated(${args}, ConstraintContext constraintContext)
								throws ConstraintViolationsException {
							return this.validate(${argNames}, constraintContext)
									.orElseThrow(ConstraintViolationsException::new);
						}

						/**
						 * Validates the arguments with the given locale and
						 * {@link ConstraintGroup#DEFAULT} and returns the validated value.
						 *
						${parameterDocs}
						 * @param locale the locale targeted for the violation messages
						 * @return the validated value
						 * @throws ConstraintViolationsException if validation fails
						 */
						default X validated(${args}, Locale locale) throws ConstraintViolationsException {
							return this.validate(${argNames}, locale).orElseThrow(ConstraintViolationsException::new);
						}

						/**
						 * Validates the arguments with the given locale and constraint context and returns
						 * the validated value.
						 *
						${parameterDocs}
						 * @param locale the locale targeted for the violation messages
						 * @param constraintContext constraint context used by conditional constraints
						 * @return the validated value
						 * @throws ConstraintViolationsException if validation fails
						 */
						default X validated(${args}, Locale locale, ConstraintContext constraintContext)
								throws ConstraintViolationsException {
							return this.validate(${argNames}, locale, constraintContext)
									.orElseThrow(ConstraintViolationsException::new);
						}
						""", "parameterDocs", parameterDocs, "args", args, "argNames", argNames);
			}

			String splittingMethods = "";
			if (i == 1) {
				splittingMethods = """
						/**
						 * Returns an {@link Arguments2Splitting} that validates this argument and the
						 * argument accepted by the given validator independently.
						 *
						 * <p>
						 * Call {@link Arguments2Splitting#apply} on the returned instance to create a
						 * validator that combines the validated values.
						 *
						 * @param validator the validator applied to the second argument
						 * @param <A2> the type of the second argument
						 * @param <Y> the type of the value produced by the given validator
						 * @return an arguments2 splitting instance
						 * @since 0.7.0
						 */
						default <A2, Y extends @Nullable Object> Arguments2Splitting<A1, A2, X, Y> split(ValueValidator<A2, Y> validator) {
							return new Arguments2Splitting<>(this, validator);
						}

						/**
						 * Returns an {@link Arguments2Combining} that validates the same argument with this
						 * validator and with the given validator.
						 *
						 * <p>
						 * Call {@link Arguments2Combining#apply} on the returned instance to create a
						 * validator that combines the validated values.
						 *
						 * @param validator the additional validator applied to the same argument
						 * @param <Y> the type of the value produced by the given validator
						 * @return an arguments2 combining instance
						 * @since 0.7.0
						 */
						default <Y extends @Nullable Object> Arguments2Combining<A1, X, Y> combine(ValueValidator<A1, Y> validator) {
							return new Arguments2Combining<>(this, validator);
						}

						/**
						 * Returns a validator that validates every element of the input iterable with this
						 * validator and collects the validated values into a collection created by the given
						 * factory. The violations of an element are located under its index ({@code [0]},
						 * {@code [0].name}) and the violations of all failing elements are accumulated.
						 * @param factory supplier of the collection that receives the validated values
						 * @param <C> the type of the resulting collection
						 * @return a validator for iterables
						 * @since 0.8.0
						 */
						default <C extends Collection<X>> Arguments1Validator<Iterable<? extends @Nullable A1>, C> liftCollection(
								Supplier<C> factory) {
							return Arguments1Validator.from(ValueValidator.super.liftCollection(factory));
						}

						/**
						 * Returns a validator that validates every element of the input iterable with this
						 * validator and collects the validated values into a {@link List}. The violations of
						 * an element are located under its index ({@code [0]}, {@code [0].name}) and the
						 * violations of all failing elements are accumulated.
						 * @return a validator for iterables
						 * @since 0.8.0
						 */
						default Arguments1Validator<Iterable<? extends @Nullable A1>, List<X>> liftList() {
							return Arguments1Validator.from(ValueValidator.super.liftList());
						}

						/**
						 * Returns a validator that validates every element of the input iterable with this
						 * validator and collects the validated values into a {@link Set} that preserves the
						 * iteration order. The violations of an element are located under its index ({@code
						 * [0]}, {@code [0].name}) and the violations of all failing elements are accumulated.
						 * @return a validator for iterables
						 * @since 0.8.0
						 */
						default Arguments1Validator<Iterable<? extends @Nullable A1>, Set<X>> liftSet() {
							return Arguments1Validator.from(ValueValidator.super.liftSet());
						}

						/**
						 * Returns a validator that validates the value contained in the input
						 * {@link Optional}, if any, and returns an {@link Optional} with the validated
						 * value. An empty optional validates successfully.
						 *
						 * @return a validator for optionals
						 * @since 0.8.0
						 */
						default Arguments1Validator<Optional<? extends A1>, Optional<@NonNull X>> liftOptional() {
							return Arguments1Validator.from(ValueValidator.super.liftOptional());
						}
						""";
			}

			String content = tpl("""
					/*
					 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
					 * SPDX-License-Identifier: Apache-2.0
					 */
					package am.ik.yavi.arguments;

					${imports}
					/**
					 * Validates ${i} argument${suffix} and produces a value of type {@code X}.
					 *
					 * <p>
					 * Validation is applicative: all violations are accumulated in the returned
					 * {@link Validated} instead of stopping at the first one, and a value is produced only
					 * when every constraint succeeds. Whether a {@code null} argument is accepted depends
					 * on how the validator is built: an argument added to the builders of
					 * {@code Yavi.schema()} is required unless it is made {@code nullable()} or
					 * {@code optional()}, and a validator built with
					 * {@link am.ik.yavi.builder.ArgumentsValidatorBuilder} accepts {@code null} unless a
					 * configured constraint rejects it (for example {@code notNull()}); see
					 * {@link am.ik.yavi.core.NullAs}.
					 *
					 * <p>
					 * Instances are usually created with
					 * {@link am.ik.yavi.builder.ArgumentsValidatorBuilder#of} or a typed builder, and with
					 * the factories of {@link ArgumentsValidators}. The default methods adapt the input type
					 * with {@link #compose}, transform the validated value with {@link #map}, and add more
					 * validators through the splitting and combining factories.
					 *
					 * Generated by ${generatedBy}
					${aParameterDocs}
					 * @param <X> the type of the value produced when validation succeeds
					 * @since 0.3.0
					 */
					@FunctionalInterface
					${classDeclaration}

					${validateMethod}

						/**
						 * Returns a validator that takes a single {@link Arguments${i}} and validates the
						 * arguments it contains.
						 *
						 * <p>
						 * This is the inverse of {@link #unwrap}. A {@code null} container is rejected with a
						 * {@link NullPointerException} when the returned validator is applied.
						 *
						 * @return a validator that takes an Arguments${i}
						 * @since 0.16.0
						 */
						default Arguments1Validator<${wrapArguments}, X> wrap() {
							return new Arguments1Validator<${wrapArguments}, X>() {
								@Override
								public Validated<X> validate(@Nullable ${wrapArguments} args, Locale locale,
										ConstraintContext constraintContext) {
									final ${arguments} nonNullArgs = Objects.requireNonNull(args);
									return ${class}.this.validate(${nonNullArgsArguments},
											locale, constraintContext);
								}

								@Override
								public Arguments1Validator<${wrapArguments}, Supplier<X>> lazy() {
									return ${class}.this.lazy().wrap();
								}

								@Override
								public ValueDescription description() {
									return ${class}.this.description();
								}
							};
						}

						/**
						 * Returns a validator that maps the value produced on success with the given
						 * function. The function is not applied when validation fails.
						 *
						 * @param mapper the function applied to the validated value
						 * @param <X2> the type of the value produced after mapping
						 * @return a validator with the mapped result type
						 * @since 0.17.0
						 */${override}
						default <X2 extends @Nullable Object> ${class}<${aTypes}, X2> map(Function<? super X, ? extends X2> mapper) {
					${mapBody}	}

						/**
						 * Returns a validator that passes the value produced on success to the given
						 * validator.
						 *
						 * <p>
						 * If this validator fails, the given validator is not invoked and its violations are
						 * not collected. The violations of the given validator are reported with the
						 * locale of the validation, also if it does not pass the locale on.
						 *
						 * @param validator the validator applied to the validated value
						 * @param <X2> the type of the value produced by the given validator
						 * @return a chained validator
						 * @since 0.11.0
						 */${override}
						default <X2 extends @Nullable Object> ${class}<${aTypes}, X2> andThen(ValueValidator<? super @NonNull X, ? extends X2> validator) {
					${andThenBody}	}

						/**
						 * Returns a validator that additionally checks the value produced by this validator
						 * with the given predicate. This is the place for a rule that spans several
						 * arguments, such as a password confirmation or a date range.
						 *
						 * <p>
						 * The predicate is evaluated only when this validator succeeds. If it returns
						 * {@code false}, a violation with the given name and message is reported; its last
						 * message argument is the produced value.
						 *
						 * <p>
						 * Rules added one after another are all checked on the produced value, and every
						 * violated rule is reported, as {@link ValueValidator#constraintOnTarget} states. A
						 * rule that is checked only when other rules hold is added after {@link #map} or
						 * {@link #andThen(ValueValidator)}.
						 *
						 * @param predicate the rule that the produced value must satisfy
						 * @param name the name of the reported violation
						 * @param violationMessage the message key and the default message format of the
						 * reported violation
						 * @return a validator with the additional rule
						 * @since 0.18.0
						 */${override}
						default ${class}<${aTypes}, X> constraintOnTarget(Predicate<? super X> predicate, String name,
								ViolationMessage violationMessage) {
							return ArgumentsValidators.constrained(this,
									TargetConstraints.<X>empty().and(predicate, name, violationMessage));
						}

						/**
						 * Returns a validator that converts its input with the given function before
						 * validating it.
						 *
						 * <p>
						 * The function is not validated; its result is passed to this validator.
					${composeDoc}	 *
						 * @param mapper the function that converts the input of the new validator
						 * @param <A> the input type of the new validator
						 * @return a validator with the adapted input type
						 * @since 0.7.0
						 */
					${composeBody}${descriptionMethod}
						/**
						 * Returns a validator that validates like this validator and describes its
						 * argument${suffix} with the given description.
						 *
						 * @param description the description of the argument${suffix}
						 * @return a validator with the given description
						 * @since 0.18.0
						 * @see #description()
						 */${override}
						default ${class}<${aTypes}, X> describedAs(ValueDescription description) {
					${describedAsBody}	}

					${preprocessAndNamed}
						/**
						 * Returns a validator that produces a {@link Supplier} of the validated value.
						 *
						 * <p>
						 * The supplier is created only when validation succeeds; obtaining the value from it
						 * applies the mapper at that time. The default implementation throws
						 * {@link UnsupportedOperationException}; concrete validators override it.
						 *
						 * @return a validator that produces a supplier of the validated value
						 * @since 0.10.0
						 */
						default ${class}<${aTypes}, Supplier<X>> lazy() {
							throw new UnsupportedOperationException("lazy is not implemented!");
						}
					${validateConvenienceMethods}
					${splittingMethods}
					}

					""", "i", i, "suffix", suffix, "imports", imports, "generatedBy", GENERATED_BY, "aParameterDocs",
					joinLines(1, i, j -> "\n * @param <A" + j + "> the type of the argument at position " + j),
					"classDeclaration", classDeclaration, "validateMethod", validateMethod, "wrapArguments",
					wrapArguments, "arguments", arguments, "class", className, "nonNullArgsArguments",
					nonNullArgsArguments, "override", override, "aTypes", aTypes, "mapBody", mapBody, "andThenBody",
					andThenBody, "composeDoc", composeDoc, "composeBody", composeBody, "descriptionMethod",
					descriptionMethod, "describedAsBody", describedAsBody, "preprocessAndNamed", preprocessAndNamed,
					"validateConvenienceMethods", validateConvenienceMethods, "splittingMethods", splittingMethods);
			write("arguments/" + className + ".java", content);
		}
	}

	private static void generateDefaultArgumentValidators() throws IOException {
		for (int i = 1; i <= MAX_ARITY; i++) {
			String className = "DefaultArguments" + i + "Validator";
			String interfaceName = "Arguments" + i + "Validator";
			String aTypes = join(1, i, j -> "A" + j);
			String arguments = "Arguments" + i + "<" + aTypes + ">";
			String args = join(1, i, j -> "@Nullable A" + j + " a" + j);
			String argNames = join(1, i, j -> "a" + j);
			String mapperInputs = join(1, i, j -> "? super A" + j);
			String parameterDocs = joinLines(1, i, j -> "\t * @param a" + j + " the argument at position " + j + ", possibly {@code null}");
			String typeParameterDocs = joinLines(1, i, j -> " * @param <A" + j + "> the type of the argument at position " + j);

			String imports;
			String extraClassDoc;
			String singleFields;
			String constructorBody;
			if (i == 1) {
				imports = """
						import java.util.ArrayList;
						import java.util.List;
						import java.util.Locale;
						import java.util.function.Function;
						import java.util.function.Supplier;

						import am.ik.yavi.core.ConstraintContext;
						import am.ik.yavi.core.ConstraintDescription;
						import am.ik.yavi.core.ConstraintViolation;
						import am.ik.yavi.core.InputReader;
						import am.ik.yavi.core.Validated;
						import am.ik.yavi.core.ValueDescription;
						import am.ik.yavi.core.Validator;
						import am.ik.yavi.core.ValueValidator;
						import am.ik.yavi.core.ViolationMessage;
						import am.ik.yavi.fn.Function1;
						import org.jspecify.annotations.Nullable;
						""";
				extraClassDoc = """
						 *
						 * <p>
						 * A validator created with the public constructor validates a raw argument: a
						 * {@code null} argument is accepted unless the configured constraints reject it, and is
						 * then passed to the mapper as it is. The validators of a single value, which are the
						 * subclasses of this class, require the value instead: a {@code null} argument that
						 * the constraints accept is rejected with {@code object.notNull}, so the mapper never
						 * receives {@code null}. Such a validator accepts {@code null} with
						 * {@link ValueValidator#nullable()}, {@link ValueValidator#optional()} or
						 * {@link ValueValidator#defaultValue(Object)}.
						""";
				singleFields = """
						private final Class<?> valueType;

						/**
						 * The validator that checks that an untyped input represents the raw type of the
						 * argument, or {@code null} if the type is unknown.
						 */
						private final @Nullable ValueValidator<Object, @Nullable A1> checked;

						private final boolean required;

						/** The name under which a missing required value is reported. */
						private final String name;


						/**
						 * The function applied to an argument other than {@code null} before it is
						 * validated, or {@code null} if the argument is validated as it is.
						 *
						 * @since 0.18.0
						 */
						protected final @Nullable Function<? super A1, ? extends @Nullable A1> transform;

						""";
				constructorBody = """
						this(validator, mapper, Object.class, null, null, false);
					}

					/**
					 * Creates a validator of a single value that requires the value and knows its raw
					 * type, which is reported by {@link #description()}. Unlike a validator created with
					 * {@link #DefaultArguments1Validator(Validator, Function1)}, it rejects a
					 * {@code null} argument that the given validator accepts with
					 * {@code object.notNull}.
					 *
					 * @param validator the validator applied to the argument
					 * @param mapper the mapper applied to the validated argument
					 * @param valueType the raw type of the argument; {@code Object} or {@code Enum} if
					 * it is unknown
					 * @since 0.18.0
					 */
					protected DefaultArguments1Validator(Validator<Arguments1<A1>> validator, Function1<? super A1, ? extends X> mapper, Class<?> valueType) {
						this(validator, mapper, valueType, null);
					}

					/**
					 * Creates a validator like
					 * {@link #DefaultArguments1Validator(Validator, Function1, Class)} that applies the
					 * given function to an argument other than {@code null} before it validates it.
					 *
					 * @param validator the validator applied to the argument
					 * @param mapper the mapper applied to the validated argument
					 * @param valueType the raw type of the argument; {@code Object} or {@code Enum} if
					 * it is unknown
					 * @param transform the function applied to the argument before it is validated, or
					 * {@code null} to validate it as it is
					 * @since 0.18.0
					 */
					protected DefaultArguments1Validator(Validator<Arguments1<A1>> validator, Function1<? super A1, ? extends X> mapper, Class<?> valueType,
							@Nullable Function<? super A1, ? extends @Nullable A1> transform) {
						this(validator, mapper, valueType, checked(valueType), transform, true);
					}

					/**
					 * Creates a validator like
					 * {@link #DefaultArguments1Validator(Validator, Function1, Class, Function)} that
					 * reads an untyped input with the given conversion, as
					 * {@link ValueValidator#untyped(Class, Function)} states, instead of the one that
					 * {@link ValueValidator#untyped(Class)} chooses by the type.
					 */
					DefaultArguments1Validator(Validator<Arguments1<A1>> validator, Function1<? super A1, ? extends X> mapper, Class<A1> valueType,
							Function<Object, ? extends @Nullable A1> conversion,
							@Nullable Function<? super A1, ? extends @Nullable A1> transform) {
						this(validator, mapper, valueType, ValueValidator.<A1>passThrough().untyped(valueType, conversion), transform,
								true);
					}

					private DefaultArguments1Validator(Validator<Arguments1<A1>> validator, Function1<? super A1, ? extends X> mapper, Class<?> valueType,
							@Nullable ValueValidator<Object, @Nullable A1> checked,
							@Nullable Function<? super A1, ? extends @Nullable A1> transform, boolean required) {
						this.validator = validator;
						this.mapper = mapper;
						this.valueType = valueType;
						this.checked = checked;
						this.transform = transform;
						this.required = required;
						// the name of the first constrained property, as ValueDescription.Value.of names
						// the value; the constraints are not described here, which would evaluate their
						// arguments
						final List<String> names = new ArrayList<>();
						validator.forEachPredicates(predicates -> names.add(predicates.name()));
						this.name = names.isEmpty() ? "" : names.get(0);
					}

					/**
					 * Returns the validator that checks that an untyped input represents the given type,
					 * or {@code null} if the type is unknown ({@code Object} or {@code Enum}).
					 */
					@SuppressWarnings("unchecked")
					private static <T> @Nullable ValueValidator<Object, @Nullable T> checked(Class<?> valueType) {
						return valueType == Object.class || valueType == Enum.class ? null
								: ValueValidator.<T>passThrough().untyped((Class<T>) valueType);
					}

					/**
					 * Returns the description of the argument. A required value whose constraints
					 * accept {@code null} is described with the {@code object.notNull} constraint that
					 * it is rejected with.
					 */
					private ValueDescription.Value describe() {
						final ValueDescription.Value value = ValueDescription.Value.of(this.valueType, this.validator);
						if (!this.required || !value.acceptsNull()) {
							return value;
						}
						final List<ConstraintDescription> constraints = new ArrayList<>(value.constraints().size() + 1);
						constraints.add(new ConstraintDescription(ViolationMessage.Default.OBJECT_NOT_NULL.messageKey(), List.of(), true));
						constraints.addAll(value.constraints());
						return new ValueDescription.Value(value.name(), value.type(), constraints);
					}


					/**
					 * Returns a validator that applies the given function to an argument other than
					 * {@code null} before the function of this validator, if any, and then validates
					 * the result, as {@link ValueValidator#preprocess(Function)} states. The type of
					 * the argument is kept, so an untyped input is transformed after its type is
					 * checked.
					 *
					 * @param transform the function applied to an argument other than {@code null}
					 * @return a validator that transforms its argument first
					 * @since 0.18.0
					 */
					@Override
					public DefaultArguments1Validator<A1, X> preprocess(Function<? super A1, ? extends @Nullable A1> transform) {
						return new DefaultArguments1Validator<>(this.validator, this.mapper, this.valueType, this.checked,
								composed(transform, this.transform), this.required);
					}

					/**
					 * Returns a validator with the same constraints that reports the violations of the
					 * argument under the given name instead of the name it was built with, as
					 * {@link ValueValidator#named(String)} states. The name is the one of the
					 * {@linkplain #description() description} too.
					 *
					 * @param name the name under which the violations of the argument are reported
					 * @return a validator of the argument under the given name
					 * @since 0.18.0
					 */
					@Override
					public DefaultArguments1Validator<A1, X> named(String name) {
						return new DefaultArguments1Validator<>(this.renamed(name), this.mapper, this.valueType, this.checked,
								this.transform, this.required);
					}

					/**
					 * Returns the validator of the argument with the given name for the argument, for
					 * the subclasses to create themselves under another name.
					 *
					 * @param name the name under which the violations of the argument are reported
					 * @return the validator applied to the argument, under the given name
					 * @since 0.18.0
					 */
					protected final Validator<Arguments1<A1>> renamed(String name) {
						final String current = this.name;
						return this.validator.renamed(constrained -> constrained.equals(current) ? name : constrained);
					}

					/**
					 * Returns the function that applies the first function and then, unless the result
					 * is {@code null}, the second one.
					 *
					 * @param first the function applied first
					 * @param second the function applied to the result, or {@code null} for none
					 * @param <A1> the type of the argument
					 * @return the composed function
					 * @since 0.18.0
					 */
					protected static <A1> Function<? super A1, ? extends @Nullable A1> composed(
							Function<? super A1, ? extends @Nullable A1> first,
							@Nullable Function<? super A1, ? extends @Nullable A1> second) {
						if (second == null) {
							return first;
						}
						return a1 -> {
							final A1 transformed = first.apply(a1);
							return transformed == null ? null : second.apply(transformed);
						};
					}

					/**
					 * Describes the argument as a {@link ValueDescription.Value} with its raw type and
					 * the constraints of the validator. A required value whose constraints accept
					 * {@code null} is described with the {@code object.notNull} constraint first.
					 *
					 * @return the description of the argument
					 * @since 0.18.0
					 */
					@Override
					public ValueDescription description() {
						return this.describe();
					}

					/**
					 * Returns a validator that accepts an untyped input read with the given reader and
					 * checks that it represents the raw type of the argument, as
					 * {@link ValueValidator#untyped(Class)} states. A mismatch is reported under the name
					 * of the argument.
					 * @param reader the reader of the nodes
					 * @param <N> the type of the nodes
					 *
					 * @return a value validator for an untyped input
					 * @throws UnsupportedOperationException if the raw type of the argument is unknown
					 * ({@code Object} or {@code Enum})
					 * @since 0.18.0
					 */
					@Override
					public <N> ValueValidator<N, X> readingWith(InputReader<N> reader) {
						if (this.checked == null) {
							return Arguments1Validator.super.readingWith(reader);
						}
						return this.checked
							.readingWith(reader)
							.named(this.name)
							.andThen(this)
							.describedAs(this.describe());
					}
					""";
			}
			else {
				imports = tpl("""
						import java.util.Locale;

						import java.util.function.Supplier;

						import am.ik.yavi.core.ConstraintContext;
						import am.ik.yavi.core.Validated;

						import am.ik.yavi.core.Validator;

						import am.ik.yavi.fn.Function${i};
						import org.jspecify.annotations.Nullable;
						""", "i", i);
				extraClassDoc = """
						 * A {@code null} argument is accepted unless the configured constraints reject it,
						 * and is then passed to the mapper as it is.
						""";
				singleFields = "";
				constructorBody = """
						this.validator = validator;
						this.mapper = mapper;
					}
					""";
			}

			String lazyArguments = i == 1 ? ", this.valueType, this.checked, this.transform, this.required" : "";
			String validateExtraDoc = i == 1
					? " A required value that is {@code null} is rejected by the constraints\n\t * if one of them rejects it, and with {@code object.notNull} otherwise."
					: "";
			String validateBody;
			if (i == 1) {
				validateBody = """
						final A1 value = a1 == null || this.transform == null ? a1 : this.transform.apply(a1);
						final Validated<Arguments1<A1>> validated = this.validator.applicative()
							.validate(Arguments.of(value), locale, constraintContext);
						if (!this.required) {
							return validated.map(values -> values.map(this.mapper));
						}
						if (!validated.isValid()) {
							return Validated.failureWith(validated.errors());
						}
						if (value == null) {
							return Validated.failureWith(ConstraintViolation.of(ViolationMessage.Default.OBJECT_NOT_NULL, null, locale)
								.prefixed(this.name));
						}
						return Validated.successWith(this.mapper.apply(value));
						""";
			}
			else {
				validateBody = tpl("""
						return this.validator.applicative()
						    .validate(Arguments.of(${argNames}), locale, constraintContext)
								.map(values -> values.map(this.mapper));
						""", "argNames", argNames);
			}

			String content = tpl("""
					/*
					 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
					 * SPDX-License-Identifier: Apache-2.0
					 */
					package am.ik.yavi.arguments;

					${imports}
					/**
					 * Default {@link ${interfaceName}} that applies a {@link Validator} to an
					 * {@link Arguments${i}} container and maps the validated arguments with a
					 * {@link Function${i}}.
					 *
					 * <p>
					 * The validator is applied applicatively, so all violations are accumulated, and the
					 * mapper is applied only when validation succeeds.
					${extraClassDoc}
					 * Generated by ${generatedBy}
					${typeParameterDocs}
					 * @param <X> the type of the value produced when validation succeeds
					 * @since 0.7.0
					 */
					public class ${class}<${aTypes}, X extends @Nullable Object> implements ${interfaceName}<${aTypes}, X> {

						/** The validator applied to the {@link Arguments${i}} container. */
						protected final Validator<${arguments}> validator;

						/** The mapper applied to the validated arguments. */
						protected final Function${i}<${mapperInputs}, ? extends X> mapper;

					${singleFields}	/**
					 * Creates a validator that applies the given validator to an {@link Arguments${i}}
					 * built from the arguments and maps the validated arguments with the given function.
					 *
					 * @param validator the validator applied to the arguments
					 * @param mapper the mapper applied to the validated arguments
					 */
						public ${class}(Validator<${arguments}> validator, Function${i}<${mapperInputs}, ? extends X> mapper) {
					${constructorBody}
						/**
						 * Returns a validator that produces a {@link Supplier} of the mapped value.
						 *
						 * @return a validator that produces a supplier of the validated value
						 * @since 0.10.0
						 */
						@Override
						public ${class}<${aTypes}, Supplier<X>> lazy() {
							return new ${class}<>(this.validator, (${argNames}) -> () -> this.mapper.apply(${argNames})${lazyArguments});
						}

						/**
						 * Validates the arguments with the given validator and maps them with the configured
						 * mapper.${validateExtraDoc}
						 *
					${parameterDocs}
						 * @param locale the locale targeted for the violation messages
						 * @param constraintContext constraint context used by conditional constraints
						 * @return the mapped value or the constraint violations
						 */
						@Override
						public Validated<X> validate(${args},
								Locale locale, ConstraintContext constraintContext) {
					${validateBody}	}
					}
					""", "imports", imports, "interfaceName", interfaceName, "i", i, "extraClassDoc",
					extraClassDoc, "generatedBy", GENERATED_BY, "typeParameterDocs", typeParameterDocs, "class",
					className, "aTypes", aTypes, "arguments", arguments, "mapperInputs", mapperInputs, "singleFields",
					singleFields, "constructorBody", constructorBody, "lazyArguments", lazyArguments, "validateExtraDoc",
					validateExtraDoc, "parameterDocs", parameterDocs, "args", args, "argNames", argNames, "validateBody",
					validateBody);
			write("arguments/" + className + ".java", content);
		}
	}

	private static void generateSplittingAndCombining() throws IOException {
		for (int i = 2; i <= MAX_ARITY; i++) {
			String className = "Arguments" + i + "Splitting";
			String aTypes = join(1, i, j -> "A" + j);
			String rDecls = join(1, i, j -> "R" + j + " extends @Nullable Object");
			String rNames = join(1, i, j -> "R" + j);
			String argNames = join(1, i, j -> "a" + j);
			String rVars = join(1, i, j -> "r" + j);
			String rSuper = join(1, i, j -> "? super R" + j);
			String parameterDocs = joinLines(1, i, j -> "\t * @param v" + j + " the validator applied to the argument at position " + j);
			String aDocs = joinLines(1, i, j -> " * @param <A" + j + "> the type of the argument at position " + j);
			String rDocs = joinLines(1, i, j -> " * @param <R" + j + "> the type of the value produced for the argument at position " + j);
			String fields = concat(1, i, j -> "\t/** The validator applied to the argument at position " + j + ". */\n\tprotected final ValueValidator<? super A" + j + ", ? extends R" + j + "> v" + j + ";\n\n");
			String constructorParameters = join(1, i, j -> "ValueValidator<? super A" + j + ", ? extends R" + j + "> v" + j);
			String assignments = concat(1, i, j -> "\t\tthis.v" + j + " = v" + j + ";\n");
			String validates = join(1, i, j -> "v" + j + ".validate(a" + j + ", locale, constraintContext)");
			String descriptions = join(1, i, j -> "v" + j + ".description()");

			String split = "";
			if (i < MAX_ARITY) {
				int next = i + 1;
				String nextATypes = join(1, next, j -> "A" + j);
				String nextRNames = join(1, next, j -> "R" + j);
				String nextVars = join(1, next, j -> "v" + j);
				split = tpl("""

						/**
						 * Returns a new {@link Arguments${next}Splitting} that additionally validates the
						 * argument at position ${next} with the given validator.
						 *
						 * @param v${next} the validator applied to the argument at position ${next}
						 * @param <A${next}> the type of the argument at position ${next}
						 * @param <R${next}> the type of the value produced for the argument at position ${next}
						 * @return an arguments${next} splitting instance
						 */
						public <A${next}, R${next} extends @Nullable Object> Arguments${next}Splitting<${nextATypes}, ${nextRNames}> split(ValueValidator<? super A${next}, ? extends R${next}> v${next}) {
							return new Arguments${next}Splitting<>(${nextVars});
						}
						""", "next", next, "nextATypes", nextATypes, "nextRNames", nextRNames, "nextVars", nextVars);
			}

			String content = tpl("""
					/*
					 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
					 * SPDX-License-Identifier: Apache-2.0
					 */
					package am.ik.yavi.arguments;

					import am.ik.yavi.core.ValidatedCombining${i};
					import am.ik.yavi.core.ValueDescription;
					import am.ik.yavi.core.ValueValidator;
					import am.ik.yavi.fn.Function${i};
					import org.jspecify.annotations.Nullable;

					/**
					 * Combines ${i} validators that validate distinct arguments into a validator for those
					 * arguments.
					 *
					 * <p>
					 * Each argument is validated with its own {@link ValueValidator}. The validators are
					 * applied independently: all violations are accumulated, and the function passed to
					 * {@link #apply} is applied only when every validation succeeds. Instances are created
					 * with {@link ArgumentsValidators#split} or by chaining {@code split} on an existing
					 * instance.
					 *
					 * Generated by
					 * ${generatedBy}
					 *
					${aDocs}
					${rDocs}
					 * @since 0.7.0
					 */
					public class ${class}<${aTypes}, ${rDecls}> {
					${fields}
						/**
						 * Creates an instance with the given validators, one per argument.
						 *
					${parameterDocs}
						 */
						public ${class}(${constructorParameters}) {
					${assignments}	}

						/**
						 * Returns a validator that applies the validators of this instance to the arguments
						 * and combines the validated values with the given function.
						 *
						 * <p>
						 * All violations are accumulated and the function is applied only when every
						 * validation succeeds.
						 * The validator describes its arguments as
						 * {@link ValueDescription.Properties} with one property per argument, named as
						 * {@link ValueDescription.Properties#ofArguments} states.
						 *
						 * @param f the function that combines the validated values
						 * @param <X> the type of the value produced by the function
						 * @return a validator for the ${i} arguments
						 */
						public <X extends @Nullable Object> Arguments${i}Validator<${aTypes}, X> apply(
								Function${i}<${rSuper}, ? extends X> f) {
							return ArgumentsValidators.derived(
									(${argNames}, locale, constraintContext) -> new ValidatedCombining${i}<>(
											${validates}).apply(f::apply),
									() -> (${argNames}, locale, constraintContext) -> new ValidatedCombining${i}<>(
											${validates})
										.apply((${rVars}) -> () -> f.apply(${rVars})),
									() -> ValueDescription.Properties.ofArguments(${descriptions}));
						}
					${split}
					}
					""", "i", i, "generatedBy", GENERATED_BY, "aDocs", aDocs, "rDocs", rDocs, "class", className,
					"aTypes", aTypes, "rDecls", rDecls, "fields", fields, "parameterDocs", parameterDocs,
					"constructorParameters", constructorParameters, "assignments", assignments, "rSuper", rSuper,
					"argNames", argNames, "validates", validates, "rVars", rVars, "descriptions", descriptions,
					"split", split);
			write("arguments/" + className + ".java", content);

			String combiningClass = "Arguments" + i + "Combining";
			String vFields = concat(1, i, j -> "\t/** The validator applied to the input at position " + j + ". */\n\tprotected final ValueValidator<? super A, ? extends R" + j + "> v" + j + ";\n");
			String vConstructorParameters = join(1, i, j -> "ValueValidator<? super A, ? extends R" + j + "> v" + j);
			String vAssignments = concat(1, i, j -> "\t\tthis.v" + j + " = v" + j + ";\n");
			String inputDescriptions = joinLines(1, i, j -> "\t * @param v" + j + " the validator applied to the input at position " + j);
			String rInputDocs = joinLines(1, i, j -> " * @param <R" + j + "> the type of the value produced by the validator at position " + j);
			String validateAll = join(1, i, j -> combiningClass + ".this.v" + j + ".validate(a, locale, constraintContext)");
			String combine = "";
			if (i < MAX_ARITY) {
				int next = i + 1;
				String nextRNames = join(1, next, j -> "R" + j);
				String nextVars = join(1, next, j -> "v" + j);
				combine = tpl("""

						/**
						 * Returns a new {@link Arguments${next}Combining} that additionally validates the
						 * input with the given validator.
						 *
						 * @param v${next} the additional validator applied to the input
						 * @param <R${next}> the type of the value produced by the additional validator
						 * @return an arguments${next} combining instance
						 */
						public <R${next} extends @Nullable Object> Arguments${next}Combining<A, ${nextRNames}> combine(ValueValidator<? super A, ? extends R${next}> v${next}) {
							return new Arguments${next}Combining<>(${nextVars});
						}
						""", "next", next, "nextRNames", nextRNames, "nextVars", nextVars);
			}

			String combiningContent = tpl("""
					/*
					 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
					 * SPDX-License-Identifier: Apache-2.0
					 */
					package am.ik.yavi.arguments;

					import am.ik.yavi.core.ConstraintContext;
					import am.ik.yavi.core.Validated;
					import am.ik.yavi.core.ValidatedCombining${i};
					import am.ik.yavi.core.ValueValidator;
					import am.ik.yavi.fn.Function${i};
					import java.util.Locale;
					import java.util.function.Supplier;
					import org.jspecify.annotations.Nullable;

					/**
					 * Combines ${i} validators that validate the same input into a single validator.
					 *
					 * <p>
					 * This is useful for cross-field validation: every validator receives the same input.
					 * The validators are applied independently, all violations are accumulated, and the
					 * function passed to {@link #apply} is applied only when every validation succeeds.
					 * Instances are created with {@link ArgumentsValidators#combine} or by chaining
					 * {@code combine} on an existing instance.
					 *
					 * Generated by ${generatedBy}
					 *
					 * @param <A> the type of the input validated by all validators
					${rInputDocs}
					 * @since 0.7.0
					 */
					public class ${class}<A, ${rDecls}> {

					${vFields}
						/**
						 * Creates an instance with the given validators, which all receive the same input.
						 *
					${inputDescriptions}
						 */
						public ${class}(${vConstructorParameters}) {
					${vAssignments}	}

						/**
						 * Returns a validator that applies every validator of this instance to the input and
						 * combines the validated values with the given function.
						 *
						 * <p>
						 * All violations are accumulated and the function is applied only when every
						 * validation succeeds.
						 *
						 * @param f the function that combines the validated values
						 * @param <X> the type of the value produced by the function
						 * @return a validator for the input
						 */
						public <X extends @Nullable Object> Arguments1Validator<A, X> apply(Function${i}<${rSuper}, ? extends X> f) {
							return new Arguments1Validator<A, X>() {
								@Override
								public Validated<X> validate(@Nullable A a, Locale locale, ConstraintContext constraintContext) {
									return new ValidatedCombining${i}<>(${validateAll}).apply(f::apply);
								}

								@Override
								public Arguments1Validator<A, Supplier<X>> lazy() {
									return (a, locale, constraintContext) -> new ValidatedCombining${i}<>(
											${validateAll})
										.apply((${rVars}) -> () -> f.apply(${rVars}));
								}
							};
						}
					${combine}

					}
					""", "i", i, "generatedBy", GENERATED_BY, "rInputDocs", rInputDocs, "class", combiningClass,
					"rDecls", rDecls, "vFields", vFields, "inputDescriptions", inputDescriptions,
					"vConstructorParameters", vConstructorParameters, "vAssignments", vAssignments, "rSuper", rSuper,
					"validateAll", validateAll, "rVars", rVars, "combine", combine);
			write("arguments/" + combiningClass + ".java", combiningContent);
		}
	}

	private static void generateArgumentsValidatorsFactory() throws IOException {
		StringBuilder constrainedMethods = new StringBuilder();
		for (int i = 1; i <= MAX_ARITY; i++) {
			String aTypes = join(1, i, j -> "A" + j);
			String args = join(1, i, j -> "@Nullable A" + j + " a" + j);
			String argNames = join(1, i, j -> "a" + j);
			String typeParamDocs = joinLines(1, i,
					j -> "\t * @param <A" + j + "> type of the argument at position " + j);
			String singleExtra = i == 1 ? """

					@Override
					public Arguments1Validator<A1, X> describedAs(ValueDescription description) {
						return constrained(validator.describedAs(description), constraints);
					}

					@Override
					public <N> ValueValidator<N, X> readingWith(InputReader<N> reader) {
						return constraints.constrain(validator.readingWith(reader));
					}

					@Override
					public Arguments1Validator<A1, X> preprocess(Function<? super A1, ? extends @Nullable A1> transform) {
						return constrained(validator.preprocess(transform), constraints);
					}

					@Override
					public Arguments1Validator<A1, X> named(String name) {
						return constrained(validator.named(name), constraints.prefixed(name));
					}
					""" : "\n";
			constrainedMethods.append(tpl("""
					/**
					 * Returns a validator that checks the value produced by the given validator with
					 * the given rules, and that checks a rule added with {@code constraintOnTarget}
					 * together with them. This is what {@link #constraintOnTarget} uses, and what
					 * {@link am.ik.yavi.input.ObjectInputValidator.WithArguments} applies when a rule
					 * is added to the validator of typed arguments.
					 * @param validator the validator whose values are checked with the rules
					 * @param constraints the rules that the produced value must satisfy
					${typeParamDocs}
					 * @param <X> the type of the produced value
					 * @return a validator that checks the rules on the produced value
					 * @since 0.19.0
					 */
					public static <${aTypes}, X extends @Nullable Object> Arguments${i}Validator<${aTypes}, X> constrained(Arguments${i}Validator<${aTypes}, X> validator,
							TargetConstraints<X> constraints) {
						return new Arguments${i}Validator<${aTypes}, X>() {
							@Override
							public Validated<X> validate(${args}, Locale locale, ConstraintContext constraintContext) {
								return validator.validate(${argNames}, locale, constraintContext)
									.flatMap(x -> constraints.check(x, locale));
							}

							@Override
							public Arguments${i}Validator<${aTypes}, Supplier<X>> lazy() {
								return validator.lazy()
									.andThen((xSupplier, locale, constraintContext) -> constraints
										.check(Objects.requireNonNull(xSupplier).get(), locale)
										.map(x -> () -> x));
							}

							@Override
							public ValueDescription description() {
								return validator.description();
							}

							@Override
							public Arguments${i}Validator<${aTypes}, X> constraintOnTarget(Predicate<? super X> predicate, String name,
									ViolationMessage violationMessage) {
								return constrained(validator, constraints.and(predicate, name, violationMessage));
							}
					${singleExtra}		};
					}

					""", "i", i, "aTypes", aTypes, "args", args, "argNames", argNames, "singleExtra", singleExtra,
					"typeParamDocs", typeParamDocs));
		}

		StringBuilder derivedMethods = new StringBuilder();
		for (int i = 2; i <= MAX_ARITY; i++) {
			String aTypes = join(1, i, j -> "A" + j);
			String args = join(1, i, j -> "@Nullable A" + j + " a" + j);
			String argNames = join(1, i, j -> "a" + j);
			derivedMethods.append(tpl("""
					/**
					 * Returns a validator that validates with the given validator and takes its lazy
					 * variant and its description from the given suppliers.
					 */
					static <${aTypes}, X extends @Nullable Object> Arguments${i}Validator<${aTypes}, X> derived(Arguments${i}Validator<${aTypes}, X> validator,
							Supplier<Arguments${i}Validator<${aTypes}, Supplier<X>>> lazy, Supplier<ValueDescription> description) {
						return new Arguments${i}Validator<${aTypes}, X>() {
							@Override
							public Validated<X> validate(${args}, Locale locale, ConstraintContext constraintContext) {
								return validator.validate(${argNames}, locale, constraintContext);
							}

							@Override
							public Arguments${i}Validator<${aTypes}, Supplier<X>> lazy() {
								return lazy.get();
							}

							@Override
							public ValueDescription description() {
								return description.get();
							}
						};
					}

					""", "i", i, "aTypes", aTypes, "args", args, "argNames", argNames));
		}

		StringBuilder splitMethods = new StringBuilder();
		StringBuilder combineMethods = new StringBuilder();
		StringBuilder traverseMethods = new StringBuilder();
		StringBuilder sequenceMethods = new StringBuilder();
		for (int i = 2; i <= MAX_ARITY; i++) {
			String aTypes = join(1, i, j -> "A" + j);
			String rDecls = join(1, i, j -> "R" + j + " extends @Nullable Object");
			String rNames = join(1, i, j -> "R" + j);
			String splitParameters = join(1, i, j -> "ValueValidator<? super A" + j + ", ? extends R" + j + "> v" + j);
			String combineParameters = join(1, i, j -> "ValueValidator<? super A, ? extends R" + j + "> v" + j);
			String vNames = join(1, i, j -> "v" + j);
			String vDocs = joinLines(1, i, j -> "\t * @param v" + j + " the validator applied to the argument at position " + j);
			String aDocs = joinLines(1, i, j -> "\t * @param <A" + j + "> the type of the argument at position " + j);
			String rDocs = joinLines(1, i, j -> "\t * @param <R" + j + "> the type of the value produced for the argument at position " + j);
			String inputDocs = joinLines(1, i, j -> "\t * @param v" + j + " the validator applied to the input at position " + j);
			String rInputDocs = joinLines(1, i, j -> "\t * @param <R" + j + "> the type of the value produced by the validator at position " + j);
			splitMethods.append(tpl("""
					/**
					 * Returns an {@link Arguments${i}Splitting} that validates the ${i} arguments with the
					 * given validators.
					 *
					${vDocs}
					${aDocs}
					${rDocs}
					 * @return an arguments${i} splitting instance
					 */
					public static <${aTypes}, ${rDecls}> Arguments${i}Splitting<${aTypes}, ${rNames}> split(${splitParameters}) {
						return new Arguments${i}Splitting<>(${vNames});
					}

					""", "i", i, "vDocs", vDocs, "aDocs", aDocs, "rDocs", rDocs, "aTypes", aTypes, "rDecls", rDecls,
					"rNames", rNames, "splitParameters", splitParameters, "vNames", vNames));
			combineMethods.append(tpl("""
					/**
					 * Returns an {@link Arguments${i}Combining} that validates the same input with the
					 * given validators.
					 *
					${inputDocs}
					 * @param <A> the type of the input validated by all validators
					${rInputDocs}
					 * @return an arguments${i} combining instance
					 */
					public static <A, ${rDecls}> Arguments${i}Combining<A, ${rNames}> combine(${combineParameters}) {
						return new Arguments${i}Combining<>(${vNames});
					}

					""", "i", i, "inputDocs", inputDocs, "rInputDocs", rInputDocs, "rDecls", rDecls, "rNames", rNames,
					"combineParameters", combineParameters, "vNames", vNames));
		}
		for (int i = 1; i <= MAX_ARITY; i++) {
			String aTypes = join(1, i, j -> "A" + j);
			String superA = join(1, i, j -> "? super A" + j);
			String aDocs = joinLines(1, i, j -> "\t * @param <A" + j + "> the type of the argument at position " + j);
			String argNames = join(1, i, j -> "a" + j);
			traverseMethods.append(tpl("""
					/**
					 * Returns a validator that validates each element of the given iterable with the
					 * validator produced by the given function and collects the validated values into a
					 * {@link List}. All elements are validated and the violations of all failing elements
					 * are accumulated.
					 *
					 * @param values the values to validate
					 * @param f the function that produces a validator for an element
					${aDocs}
					 * @param <R> the type of the value produced for each element
					 * @param <T> the type of the elements to validate
					 * @return a validator that produces a list of validated values
					 */
					public static <${aTypes}, R extends @Nullable Object, T> Arguments${i}Validator<${aTypes}, List<R>> traverse${i}(
							Iterable<T> values,
							Function<? super T, ? extends Arguments${i}Validator<${superA}, ? extends R>> f) {
						return (${argNames}, locale, constraintContext) ->
							Validated.traverse(values, f.andThen(validator -> validator.validate(${argNames}, locale, constraintContext)));
					}

					""", "i", i, "aDocs", aDocs, "aTypes", aTypes, "superA", superA, "argNames", argNames));
			sequenceMethods.append(tpl("""
					/**
					 * Returns a validator that applies every given validator to the same arguments and
					 * collects the results into a {@link List}. All validators are applied and the
					 * violations of all failing validations are accumulated.
					 *
					 * @param values the validators to apply
					${aDocs}
					 * @param <R> the type of the value produced for each validator
					 * @return a validator that produces a list of validated values
					 */
					public static <${aTypes}, R extends @Nullable Object> Arguments${i}Validator<${aTypes}, List<R>> sequence${i}(
							Iterable<? extends Arguments${i}Validator<${superA}, ? extends R>> values) {
						return traverse${i}(values, identity());
					}

					""", "i", i, "aDocs", aDocs, "aTypes", aTypes, "superA", superA));
		}

		String content = tpl("""
				/*
				 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
				 * SPDX-License-Identifier: Apache-2.0
				 */
				package am.ik.yavi.arguments;

				import java.util.Collection;
				import java.util.List;
				import java.util.Locale;
				import java.util.Objects;
				import java.util.Optional;
				import java.util.Set;
				import java.util.function.Function;
				import java.util.function.Predicate;
				import java.util.function.Supplier;

				import am.ik.yavi.core.ConstraintContext;
				import am.ik.yavi.core.InputReader;
				import am.ik.yavi.core.TargetConstraints;
				import am.ik.yavi.core.Validated;
				import am.ik.yavi.core.ValueDescription;
				import am.ik.yavi.core.ValueValidator;
				import am.ik.yavi.core.ViolationMessage;
				import org.jspecify.annotations.NonNull;
				import org.jspecify.annotations.Nullable;

				import static java.util.function.Function.identity;

				/**
				 * Factory methods for validators that handle multiple arguments.
				 *
				 * <p>
				 * {@code split} validates distinct arguments with separate validators, while
				 * {@code combine} applies several validators to the same input, for example for
				 * cross-field validation. {@code traverseN} and {@code sequenceN} apply one or more
				 * {@code ArgumentsNValidator} instances to a collection of inputs and collect the
				 * results. The {@code lift*} methods lift a {@link ValueValidator} to collections or
				 * optionals. The returned validators accumulate all violations.
				 *
				 * <p>
				 * This class only provides static methods; it is not instantiated.
				 *
				 * Generated by
				 * ${generatedBy}
				 *
				 * @since 0.7.0
				 */
				public class ArgumentsValidators {

					/**
					 * Creates an instance. Use the static factory methods instead.
					 */
					public ArgumentsValidators() {
					}

				${constrainedMethods}
				${derivedMethods}
				${splitMethods}
				${combineMethods}
				${traverseMethods}
				${sequenceMethods}
					/**
					 * Returns a validator that validates every element of the input iterable with the
					 * given validator and collects the validated values into a collection created by the
					 * given factory. The violations of an element are located under its index
					 * ({@code [0]}, {@code [0].name}) and the violations of all failing elements are
					 * accumulated.
					 * @param validator the validator applied to each element
					 * @param factory supplier of the collection that receives the validated values
					 * @param <A1> the element type of the input iterable
					 * @param <R> the type produced for each element
					 * @param <C> the type of the resulting collection
					 * @return a validator for iterables
					 * @since 0.8.0
					 */
					public static <A1, R extends @Nullable Object, C extends Collection<R>> Arguments1Validator<Iterable<? extends @Nullable A1>, C> liftCollection(
							ValueValidator<? super A1, ? extends R> validator, Supplier<C> factory) {
						return Arguments1Validator
								.from(ValueValidator.liftCollection(validator, factory));
					}

					/**
					 * Returns a validator that validates every element of the input iterable with the
					 * given validator and collects the validated values into a {@link List}. The
					 * violations of an element are located under its index ({@code [0]}, {@code
					 * [0].name}) and the violations of all failing elements are accumulated.
					 * @param validator the validator applied to each element
					 * @param <A1> the element type of the input iterable
					 * @param <R> the type produced for each element
					 * @return a validator for iterables
					 */
					public static <A1, R extends @Nullable Object> Arguments1Validator<Iterable<? extends @Nullable A1>, List<R>> liftList(
							ValueValidator<? super A1, ? extends R> validator) {
						return Arguments1Validator.from(ValueValidator.liftList(validator));
					}

					/**
					 * Returns a validator that validates every element of the input iterable with the
					 * given validator and collects the validated values into a {@link Set} that preserves
					 * the iteration order. The violations of an element are located under its index
					 * ({@code [0]}, {@code [0].name}) and the violations of all failing elements are
					 * accumulated.
					 * @param validator the validator applied to each element
					 * @param <A1> the element type of the input iterable
					 * @param <R> the type produced for each element
					 * @return a validator for iterables
					 * @since 0.8.0
					 */
					public static <A1, R extends @Nullable Object> Arguments1Validator<Iterable<? extends @Nullable A1>, Set<R>> liftSet(
							ValueValidator<? super A1, ? extends R> validator) {
						return Arguments1Validator.from(ValueValidator.liftSet(validator));
					}

					/**
					 * Returns a validator that validates the value contained in the input
					 * {@link Optional}, if any, and returns an {@link Optional} with the validated value.
					 * An empty optional validates successfully.
					 *
					 * @param validator the validator applied to the contained value
					 * @param <A1> the contained type of the input optional
					 * @param <R> the type produced for the contained value
					 * @return a validator for optionals
					 * @since 0.8.0
					 */
					public static <A1, R extends @Nullable Object> Arguments1Validator<Optional<? extends A1>, Optional<@NonNull R>> liftOptional(
							ValueValidator<? super A1, ? extends R> validator) {
						return Arguments1Validator.from(ValueValidator.liftOptional(validator));
					}

				}
				""", "generatedBy", GENERATED_BY, "constrainedMethods", constrainedMethods.toString(), "derivedMethods",
				derivedMethods.toString(), "splitMethods", splitMethods.toString(), "combineMethods",
				combineMethods.toString(), "traverseMethods", traverseMethods.toString(), "sequenceMethods",
				sequenceMethods.toString());
		write("arguments/ArgumentsValidators.java", content);
	}

	private record Track(boolean reversible, String prefix, String definition, String valueValidator,
			String nullAccepting, String embeddedValidator, String root, String trackDoc) {
	}

	private static Track plainTrack() {
		return new Track(false, "", "ArgumentDefinition", "ValueValidator", "NullAcceptingValueValidator",
				"ValueValidator<? super Map<String, ? extends @Nullable Object>, T>", "schema", "");
	}

	private static Track reversibleTrack() {
		return new Track(true, "Reversible", "ReversibleArgumentDefinition", "ReversibleValueValidator",
				"ReversibleValueValidator.NullAccepting",
				"ReversibleValueValidator<Map<String, ? extends @Nullable Object>, T>", "reversibleSchema", """
						 * <p>
						 * This is a builder of {@link am.ik.yavi.validator.Yavi#reversibleSchema()}: every
						 * argument is one that can be written back, so where a builder of
						 * {@link am.ik.yavi.validator.Yavi#schema()} takes a {@link ValueValidator}, this one
						 * takes a {@link ReversibleValueValidator}, and a validator that does not know its
						 * reverse does not compile. In return, {@code fromMapReversible} builds a validator
						 * that also writes the result back as the map it is read from.
						 *
						""");
	}

	private record ScalarArg(String method, String type, String constraint, String example, String conversion) {
	}

	private static final List<ScalarArg> SCALAR_ARGS = List.of(
			new ScalarArg("bigDecimal", "BigDecimal", "BigDecimalConstraint", "numeric.greaterThan", "toBigDecimal()"),
			new ScalarArg("bigInteger", "BigInteger", "BigIntegerConstraint", "numeric.greaterThan",
					"toBigInteger()"),
			new ScalarArg("boolean", "Boolean", "BooleanConstraint", "boolean.isTrue", "instanceOf(Boolean.class)"),
			new ScalarArg("double", "Double", "DoubleConstraint", "numeric.greaterThan", "toDouble()"),
			new ScalarArg("float", "Float", "FloatConstraint", "numeric.greaterThan", "toFloat()"),
			new ScalarArg("instant", "Instant", "InstantConstraint", "temporal.past", "toInstant()"),
			new ScalarArg("integer", "Integer", "IntegerConstraint", "numeric.greaterThan", "toInteger()"),
			new ScalarArg("localDateTime", "LocalDateTime", "LocalDateTimeConstraint", "temporal.past",
					"toLocalDateTime()"),
			new ScalarArg("localTime", "LocalTime", "LocalTimeConstraint", "temporal.past", "toLocalTime()"),
			new ScalarArg("localDate", "LocalDate", "LocalDateConstraint", "temporal.past", "toLocalDate()"),
			new ScalarArg("long", "Long", "LongConstraint", "numeric.greaterThan", "toLong()"),
			new ScalarArg("offsetDateTime", "OffsetDateTime", "OffsetDateTimeConstraint", "temporal.past",
					"toOffsetDateTime()"),
			new ScalarArg("short", "Short", "ShortConstraint", "numeric.greaterThan", "toShort()"),
			new ScalarArg("string", "String", "CharSequenceConstraint", "charSequence.notBlank",
					"instanceOf(String.class)"),
			new ScalarArg("yearMonth", "YearMonth", "YearMonthConstraint", "temporal.past", "toYearMonth()"),
			new ScalarArg("year", "Year", "YearConstraint", "temporal.past", "toYear()"),
			new ScalarArg("zonedDateTime", "ZonedDateTime", "ZonedDateTimeConstraint", "temporal.past",
					"toZonedDateTime()"));

	private static final class BuilderContext {

		final Track track;

		final int i;

		final String className;

		final String nextClass;

		final String prevDefinitions;

		final String initDefinitions;

		final String initResults;

		final String initArguments;

		final String initRDecls;

		final String aTypes;

		final String rTypes;

		final String rDecls;

		final String rSuper;

		final String argNames;

		final String typeDecls;

		final String typeUses;

		final String ctorParams;

		final String ctorArgs;

		final String listTypeDecls;

		final String listTypeUses;

		final String listCtorParams;

		final String prevA;

		final String prevR;

		final String thisD;

		final String thisDValidators;

		final String typeParamDocs;

		final String rParamDocs;

		BuilderContext(Track track, int i) {
			this.track = track;
			this.i = i;
			this.className = i > 0 ? track.prefix + "Arguments" + i + "ValidatorBuilder" : track.prefix + "YaviSchema";
			this.nextClass = track.prefix + "Arguments" + (i + 1) + "ValidatorBuilder";
			this.prevDefinitions = i > 0 ? join(1, i, j -> "this.d" + j) + ", " : "";
			this.initDefinitions = i > 1 ? join(1, i - 1, j -> "this.d" + j) + ", " : "";
			this.initResults = i > 1 ? join(1, i - 1, j -> "R" + j) + ", " : "";
			this.initArguments = i > 1 ? join(1, i - 1, j -> "A" + j) + ", " : "";
			this.initRDecls = i > 1 ? join(1, i - 1, j -> "R" + j + " extends @Nullable Object") + ", " : "";
			this.aTypes = join(1, i, j -> "A" + j);
			this.rTypes = join(1, i, j -> "R" + j);
			this.rDecls = join(1, i, j -> "R" + j + " extends @Nullable Object");
			this.rSuper = join(1, i, j -> "? super R" + j);
			this.argNames = join(1, i, j -> "a" + j);
			this.typeDecls = i > 0 ? this.aTypes + ", " + this.rDecls : "";
			this.typeUses = i > 0 ? this.aTypes + ", " + this.rTypes : "";
			this.ctorParams = i > 0
					? join(1, i, j -> track.definition + "<A" + j + ", R" + j + "> d" + j) : "";
			this.ctorArgs = i > 0 ? join(1, i, j -> "d" + j) : "";
			this.listTypeDecls = this.initArguments + "E, " + this.initRDecls + "T extends @Nullable Object";
			this.listTypeUses = this.initArguments + "List<? extends @Nullable E>, " + this.initResults + "List<T>";
			this.listCtorParams = (i > 1
					? join(1, i - 1, j -> track.definition + "<A" + j + ", R" + j + "> d" + j) + ", " : "")
					+ track.definition + "<List<? extends @Nullable E>, List<T>> d" + i;
			this.prevA = i > 0 ? this.aTypes + ", " : "";
			this.prevR = i > 0 ? this.rTypes + ", " : "";
			this.thisD = join(1, i, j -> "this.d" + j);
			this.thisDValidators = join(1, i, j -> "this.d" + j + ".validator()");
			this.typeParamDocs = i > 0
					? "\n" + joinLines(1, i, j -> j == 1 ? " * @param <A1> type of the first argument"
							: " * @param <A" + j + "> type of argument at position " + j) : "";
			this.rParamDocs = i > 0
					? "\n" + joinLines(1, i, j -> j == 1
							? " * @param <R1> type of the validated value of the first argument"
							: " * @param <R" + j + "> type of the validated value of argument at position " + j) : "";
		}

	}

	private static void generateBuilders() throws IOException {
		for (Track track : new Track[] { plainTrack(), reversibleTrack() }) {
			for (int i = 0; i <= MAX_ARITY; i++) {
				BuilderContext c = new BuilderContext(track, i);
				String content = builderContent(c);
				if (track.reversible) {
					content = content.replaceAll("@since 0\\.1[0-7]\\.\\d+", "@since 0.18.0");
				}
				write("builder/" + c.className + ".java", content);
			}
		}
	}

	private static String builderImports(BuilderContext c) {
		StringBuilder imports = new StringBuilder();
		imports.append("import java.math.BigDecimal;\n")
			.append("import java.math.BigInteger;\n")
			.append("import java.time.Instant;\n")
			.append("import java.time.LocalDateTime;\n")
			.append("import java.time.LocalDate;\n")
			.append("import java.time.LocalTime;\n")
			.append("import java.time.OffsetDateTime;\n")
			.append("import java.time.Year;\n")
			.append("import java.time.YearMonth;\n")
			.append("import java.time.ZonedDateTime;\n");
		if (c.i != MAX_ARITY) {
			imports.append("import java.util.List;\nimport java.util.Map;\n");
		}
		else if (c.i > 0) {
			imports.append("import java.util.List;\n");
		}
		if (c.i > 0) {
			imports.append("import java.util.Objects;\n");
			imports.append("import java.util.Optional;\n");
		}
		else {
			imports.append("\n");
		}
		imports.append("import java.util.function.Function;\n");
		if (c.i > 0) {
			imports.append("import java.util.regex.Pattern;\n");
		}
		else {
			imports.append("\n");
		}
		imports.append("\n");
		imports.append("import am.ik.yavi.arguments.Arguments1;\n");
		if (c.i > 0) {
			imports.append("import am.ik.yavi.arguments.ArgumentsValidators;\n");
		}
		else {
			imports.append("\n");
		}
		if (c.i > 0) {
			imports.append("import am.ik.yavi.arguments.Arguments").append(c.i).append("Validator;\n");
		}
		else {
			imports.append("\n");
		}
		imports.append("import am.ik.yavi.constraint.BigDecimalConstraint;\n")
			.append("import am.ik.yavi.constraint.BigIntegerConstraint;\n")
			.append("import am.ik.yavi.constraint.BooleanConstraint;\n")
			.append("import am.ik.yavi.constraint.CharSequenceConstraint;\n");
		if (c.i != MAX_ARITY) {
			imports.append("import am.ik.yavi.constraint.CollectionConstraint;\n");
		}
		imports.append("import am.ik.yavi.constraint.DoubleConstraint;\n")
			.append("import am.ik.yavi.constraint.EnumConstraint;\n")
			.append("import am.ik.yavi.constraint.FloatConstraint;\n")
			.append("import am.ik.yavi.constraint.InstantConstraint;\n")
			.append("import am.ik.yavi.constraint.IntegerConstraint;\n")
			.append("import am.ik.yavi.constraint.LocalDateTimeConstraint;\n")
			.append("import am.ik.yavi.constraint.LocalDateConstraint;\n")
			.append("import am.ik.yavi.constraint.LocalTimeConstraint;\n")
			.append("import am.ik.yavi.constraint.LongConstraint;\n");
		if (c.i != MAX_ARITY) {
			imports.append("import am.ik.yavi.constraint.MapConstraint;\n");
		}
		imports.append("import am.ik.yavi.constraint.ObjectConstraint;\n")
			.append("import am.ik.yavi.constraint.OffsetDateTimeConstraint;\n")
			.append("import am.ik.yavi.constraint.ShortConstraint;\n")
			.append("import am.ik.yavi.constraint.StringValueConstraint;\n")
			.append("import am.ik.yavi.constraint.YearConstraint;\n")
			.append("import am.ik.yavi.constraint.YearMonthConstraint;\n")
			.append("import am.ik.yavi.constraint.ZonedDateTimeConstraint;\n");
		if (c.i > 0) {
			imports.append("import am.ik.yavi.core.ConstraintViolations;\n")
				.append("import am.ik.yavi.core.InputReader;\n");
		}
		imports.append("import am.ik.yavi.core.NullAcceptingValueValidator;\n");
		if (c.i > 0) {
			imports.append("import am.ik.yavi.core.Presence;\n");
		}
		if (usesConversions(c) && c.i != MAX_ARITY) {
			imports.append("import am.ik.yavi.core.UntypedConversions;\n");
		}
		if (c.i > 0) {
			imports.append("import am.ik.yavi.core.Validated;\n");
		}
		if (c.track.reversible) {
			imports.append("import am.ik.yavi.core.ReversibleValueValidator;\n");
		}
		imports.append("import am.ik.yavi.core.ValueValidator;\n");
		if (c.i != MAX_ARITY) {
			imports.append("import am.ik.yavi.meta.ConstraintMeta;\n");
		}
		if (c.i > 0) {
			imports.append("import am.ik.yavi.core.ViolationMessage;\n")
				.append("import am.ik.yavi.fn.Function").append(c.i).append(";\n")
				.append("import am.ik.yavi.input.ObjectInputValidator;\n")
				.append("import org.jspecify.annotations.NonNull;\n");
		}
		else {
			imports.append("\n");
		}
		imports.append("import org.jspecify.annotations.Nullable;\n");
		return imports.toString();
	}

	private static String builderHeader(BuilderContext c) {
		if (c.i > 0) {
			return tpl("""
					/**
					 * Builds an {@link Arguments${i}Validator} by adding one validated argument at a time.
					 *
					 * <p>
					 * Each {@code _xxx} method adds the next argument and returns the builder for the
					 * following argument. The arguments are validated together, so every violation is
					 * reported and the result is created only when all arguments are valid. The validator is
					 * created with {@code apply} after all arguments have been added, or with
					 * {@code fromMap} to read the arguments from a {@code Map<String, Object>} by their
					 * names. Instances are obtained from {@link ${prefix}YaviSchema} or from the builder of the
					 * previous argument count.
					 *
					 * <p>
					 * Besides single values, an argument can be a nested object ({@code _object} with a name
					 * and a value validator), a list ({@code _list}) or a map ({@code _map}); their
					 * violations are located under the argument name. {@code splitBy} after {@code _list}
					 * reads the list also from one text, such as the request parameter {@code tags=a,b}.
					 *
					 * <p>
					 * An argument is required: {@code null} is a violation, and the validated value is
					 * given to the function with a type that is not nullable. {@code optional()},
					 * {@code nullable()} and {@code defaultValue} apply to the last added argument and make
					 * it accept {@code null}, which changes the type of its validated value to
					 * {@code Optional<R>} or {@code @Nullable R} unless there is a default value;
					 * {@code recover} makes it accept any value, and {@code required()},
					 * {@code rejectingNull()} and {@code presence()} tell an absent value from {@code null}.
					 * {@code withheld()}, before the modifiers of an argument that is read from a key
					 * other than {@code label} and {@code typeMessage}, holds its value back from what
					 * shows the values of an object again. {@code map}, before the modifiers that decide
					 * what {@code null} produces, maps the validated value of such an argument, for example
					 * to a value object.
					 *
					 * <p>
					 * With {@code fromMap}, an argument added with {@code _embedded} is read from the same
					 * map as the other arguments and one added with {@code _rest} from the keys that no
					 * other argument defines.
					 *
					${trackDoc} * <p>
					 * The source of this class is generated by
					 * ${generatedBy}
					 *
					${typeParamDocs}${rParamDocs}
					 * @since 0.14.0
					 */
					""", "i", c.i, "prefix", c.track.prefix, "trackDoc", c.track.trackDoc, "generatedBy",
					GENERATED_BY, "typeParamDocs", c.typeParamDocs, "rParamDocs", c.rParamDocs);
		}
		return tpl("""
				/**
				 * An empty schema: describes the properties of an input by adding one at a time, and
				 * builds a validator that reads them.
				 *
				 * <p>
				 * Each {@code _xxx} method adds the next property and returns the builder for the
				 * following one. A property is an argument of the function that creates the result, so
				 * the builders call it an argument. The arguments are validated together, so every
				 * violation is reported and the result is created only when all arguments are valid. The
				 * validator is created after all arguments have been added: with {@code apply} to take
				 * them as typed arguments, or with {@code fromMap} to read them from a
				 * {@code Map<String, Object>} by their names. Instances are obtained from
				 * {@link am.ik.yavi.validator.Yavi#${root}()}. For example: <pre>{@code
				 * Arguments3Validator<String, String, Integer, Car> validator = Yavi.${root}()
				 *     ._string("manufacturer")
				 *     ._string("licensePlate", c -> c.greaterThanOrEqual(2).lessThanOrEqual(14))
				 *     ._integer("seatCount", c -> c.greaterThanOrEqual(2))
				 *     .apply(Car::new);
				 * }</pre>
				 *
				 * <p>
				 * Besides single values, an argument can be a nested object ({@code _object} with a name
				 * and a value validator), a list ({@code _list}) or a map ({@code _map}); their
				 * violations are located under the argument name. {@code splitBy} after {@code _list}
				 * reads the list also from one text, such as the request parameter {@code tags=a,b}.
				 *
				 * <p>
				 * An argument is required: {@code null} is a violation, and the validated value is
				 * given to the function with a type that is not nullable. On the returned builders,
				 * {@code optional()}, {@code nullable()} and {@code defaultValue} apply to the last added
				 * argument and make it accept {@code null}, which changes the type of its validated
				 * value to {@code Optional<R>} or {@code @Nullable R} unless there is a default value;
				 * {@code recover} makes it accept any value, and {@code required()},
				 * {@code rejectingNull()} and {@code presence()} tell an absent value from {@code null}.
				 * {@code withheld()}, before the modifiers of an argument that is read from a key
				 * other than {@code label} and {@code typeMessage}, holds its value back from what
				 * shows the values of an object again. {@code map}, before the modifiers that decide
				 * what {@code null} produces, maps the validated value of such an argument, for example
				 * to a value object.
				 *
				 * <p>
				 * With {@code fromMap}, an argument added with {@code _embedded} is read from the same
				 * map as the other arguments and one added with {@code _rest} from the keys that no
				 * other argument defines.
				 *
				${trackDoc} * <p>
				 * The source of this class is generated by
				 * ${generatedBy}
				 *
				 * @since 0.14.0
				 */
				""", "root", c.track.root, "trackDoc", c.track.trackDoc, "generatedBy", GENERATED_BY);
	}

	private static String builderContent(BuilderContext c) throws IOException {
		String imports = builderImports(c);
		String header = builderHeader(c);
		String arguments = c.i != MAX_ARITY ? argumentMethods(c) : "";
		String terminals = c.i > 0 ? builderTerminals(c) : "";
		String stages = c.i > 0 ? builderStages(c) : "";
		String classDeclaration = c.i > 0
				? "public sealed class " + c.className + "<" + c.typeDecls + ">\n permits " + c.className
						+ ".Modifiable, " + c.className + ".Recoverable, " + c.className
						+ ".Recovered, " + c.className + ".Keyed, " + c.className + ".NullAccepting, " + c.className
						+ ".OptionalAccepting {"
				: "public final class " + c.className + "\n\n{";
		String fields;
		if (c.i > 0) {
			StringBuilder fieldBuilder = new StringBuilder();
			for (int j = 1; j <= c.i; j++) {
				fieldBuilder.append("\tfinal ").append(c.track.definition).append("<A").append(j).append(", R").append(j)
					.append("> d").append(j).append(";\n\n");
			}
			StringBuilder assignmentBuilder = new StringBuilder();
			for (int j = 1; j <= c.i; j++) {
				assignmentBuilder.append("\t\tthis.d").append(j).append(" = d").append(j).append(";\n");
			}
			fields = fieldBuilder + "\t" + c.className + "(" + c.ctorParams + ") {\n" + assignmentBuilder + "\t}\n";
		}
		else {
			fields = tpl("""
					/**
					 * Creates a new builder.
					 *
					 * <p>
					 * Instances are normally obtained from
					 * {@link am.ik.yavi.validator.Yavi#${root}()}.
					 * @since 0.14.0
					 */
					public ${class}() {
					}
					""", "root", c.track.root, "class", c.className);
		}
		return tpl("""
				/*
				 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
				 * SPDX-License-Identifier: Apache-2.0
				 */
				package am.ik.yavi.builder;

				${imports}
				${header}${classDeclaration}

				${fields}${arguments}${terminals}${stages}
				}
				""", "imports", imports, "header", header, "classDeclaration", classDeclaration, "fields", fields,
				"arguments", arguments, "terminals", terminals, "stages", stages);
	}

	private static String builderTerminals(BuilderContext c) {
		StringBuilder terminals = new StringBuilder();
		if (c.i > 1) {
			terminals.append(tpl("""
					/**
					 * Builds an {@link Arguments${i}Validator} from the added arguments and the given
					 * function.
					 *
					 * <p>
					 * The function is applied only when all arguments are valid. The validator describes
					 * its arguments as {@link am.ik.yavi.core.ValueDescription.Properties} with one
					 * property per argument; an argument added without a name is named as
					 * {@link am.ik.yavi.core.ValueDescription.Properties#ofArguments} states.
					 * @param <X> type of the result
					 * @param f function that creates the result from the validated values
					 * @return a new arguments validator
					 * @throws IllegalArgumentException if two arguments have the same name
					 * @since 0.14.0
					 */
					public <X extends @Nullable Object> Arguments${i}Validator<${aTypes}, X> apply(Function${i}<${rSuper}, ? extends X> f) {
						return ArgumentsValidators.split(${thisDValidators}).<X>apply(f)
							.describedAs(${definition}.describe(${thisD}));
					}

					/**
					 * Builds an {@link Arguments${i}Validator} from the added arguments and the given
					 * function, which validates the arguments together and returns the result or the
					 * violations. This is {@link #apply} for a function that can fail, such as a
					 * factory method that checks a rule across the arguments.
					 *
					 * <p>
					 * The function is applied only when all arguments are valid. A violation it
					 * reports is located relative to the arguments: one with an empty name, as
					 * {@link Validated#failureWith(am.ik.yavi.core.ViolationMessage, Object...)}
					 * creates, is reported on the arguments as a whole.
					 * The function is not given the locale of the validation, so its violations
					 * are reported with that locale, whichever locale they were created with.
					 * @param <X> type of the result
					 * @param f function that creates the result from the validated values or reports
					 * violations
					 * @return a new arguments validator
					 * @since 0.18.0
					 */
					public <X extends @Nullable Object> Arguments${i}Validator<${aTypes}, X> flatApply(Function${i}<${rSuper}, ? extends Validated<? extends X>> f) {
						return ArgumentsValidators.split(${thisDValidators}).<Validated<? extends X>>apply(f)
							.<X>andThen((validated, locale, constraintContext) -> Validated.of(Objects.requireNonNull(validated)))
							.describedAs(${definition}.describe(${thisD}));
					}

					""", "i", c.i, "aTypes", c.aTypes, "rSuper", c.rSuper, "thisDValidators", c.thisDValidators,
					"definition", c.track.definition, "thisD", c.thisD));
		}
		else if (c.i == 1) {
			terminals.append("""
					/**
					 * Builds an {@link Arguments1Validator} from the added argument and the given
					 * function.
					 *
					 * <p>
					 * The function is applied only when the argument is valid.
					 * @param <X> type of the result
					 * @param f function that creates the result from the validated value
					 * @return a new arguments validator
					 * @since 0.14.0
					 */
					public <X extends @Nullable Object> Arguments1Validator<A1, X> apply(Function1<? super R1, ? extends X> f) {
						return Arguments1Validator.from(this.d1.validator().<X>map(f::apply));
					}

					/**
					 * Builds an {@link Arguments1Validator} from the added argument and the given
					 * function, which validates the argument further and returns the result or the
					 * violations. This is {@link #apply} for a function that can fail.
					 *
					 * <p>
					 * The function is applied only when the argument is valid. A violation it reports
					 * is located relative to the argument: one with an empty name, as
					 * {@link Validated#failureWith(am.ik.yavi.core.ViolationMessage, Object...)}
					 * creates, is reported on the argument itself.
					 * The function is not given the locale of the validation, so its violations
					 * are reported with that locale, whichever locale they were created with.
					 * @param <X> type of the result
					 * @param f function that creates the result from the validated value or reports
					 * violations
					 * @return a new arguments validator
					 * @since 0.18.0
					 */
					public <X extends @Nullable Object> Arguments1Validator<A1, X> flatApply(Function1<? super R1, ? extends Validated<? extends X>> f) {
						return Arguments1Validator.from(this.d1.validator()
							.<Validated<? extends X>>map(f::apply)
							.<X>andThen((validated, locale, constraintContext) -> Validated.of(Objects.requireNonNull(validated))));
					}

					/**
					 * Returns a validator that validates the added argument and returns its validated
					 * value as the result.
					 * @return a new arguments validator
					 * @since 0.14.0
					 */
					public Arguments1Validator<A1, R1> get() {
						return Arguments1Validator.from(this.d1.validator());
					}
					""");
		}
		String parts = join(1, c.i, j -> "this.d" + j + ".part(" + j + ")");
		String casts = join(1, c.i, j -> "(R" + j + ") values.get(" + (j - 1) + ")");
		terminals.append(tpl("""
				/**
				 * Builds a {@link ObjectInputValidator} that reads the added arguments from a
				 * {@code Map<String, Object>}, such as a parsed JSON object, by their names and
				 * creates the result with the given function.
				 *
				 * <p>
				 * Each value of the map must represent the type of its argument (see
				 * {@link ValueValidator#untyped(Class)}) and is then validated like the argument. An
				 * absent key is validated like {@code null}, unless the argument is added with
				 * {@code required()}, {@code rejectingNull()} or {@code presence()}, and an unknown
				 * key is ignored; see
				 * {@link ObjectInputValidator} for the violations of absent keys and for rejecting
				 * unknown keys. An {@code _embedded} argument reads the map itself and a
				 * {@code _rest} argument the keys that no other argument defines. A nested
				 * {@code _object}, {@code _list} or
				 * {@code _map} argument reads a map or a list whose content is checked by the
				 * {@linkplain ValueValidator#untyped() untyped} counterpart of its validator, so a
				 * nested object is added with another {@code ObjectInputValidator}.
				 *
				 * <p>
				 * The returned validator also gives the validator of typed arguments of the same
				 * schema with {@link ObjectInputValidator.WithArguments#toArgumentsValidator()},
				 * which is what {@link #apply} builds with the same function.
				 * @param <X> type of the result
				 * @param f function that creates the result from the validated values
				 * @return a new object input validator, which ignores unknown keys unless it is told
				 * to reject them and gives the validator of typed arguments
				 * @throws IllegalStateException if an argument has no name, or if it is added with a
				 * value validator that does not know its input type
				 * @throws IllegalArgumentException if two arguments define a property of the same
				 * name
				 * @since 0.18.0
				 */
				@SuppressWarnings("unchecked")
				public <X extends @Nullable Object> ObjectInputValidator.WithArguments<Arguments${i}Validator<${aTypes}, X>, X> fromMap(Function${i}<${rSuper}, ? extends X> f) {
					return ObjectInputValidator.WithArguments.of(
							ObjectInputValidator.of(List.of(${parts}), values -> f.apply(${casts})), this.apply(f),
							(validator, constraints) -> ArgumentsValidators.constrained(validator, constraints));
				}

				/**
				 * Builds a {@link ObjectInputValidator} that reads the added arguments like
				 * {@link #fromMap} and creates the result with the given function, which validates
				 * the arguments together and returns the result or the violations. This is
				 * {@code fromMap} for a function that can fail, such as a factory method that
				 * checks a rule across the properties.
				 *
				 * <p>
				 * The function is applied only when all arguments are valid. A violation it
				 * reports is located relative to the map: one with an empty name, as
				 * {@link Validated#failureWith(am.ik.yavi.core.ViolationMessage, Object...)}
				 * creates, is reported on the map itself and takes the name of the property the
				 * validator is applied to. Read another tree model with
				 * {@code flatFromMap(f).readingWith(reader)}.
				 * The function is not given the locale of the validation, so its violations
				 * are reported with that locale, whichever locale they were created with.
				 *
				 * <p>
				 * The returned validator also gives the validator of typed arguments of the same
				 * schema with {@link ObjectInputValidator.WithArguments#toArgumentsValidator()},
				 * which is what {@link #flatApply} builds with the same function.
				 * @param <X> type of the result
				 * @param f function that creates the result from the validated values or reports
				 * violations
				 * @return a new object input validator that gives the validator of typed arguments
				 * @throws IllegalStateException as {@link #fromMap} does
				 * @throws IllegalArgumentException as {@link #fromMap} does
				 * @since 0.18.0
				 */
				@SuppressWarnings("unchecked")
				public <X extends @Nullable Object> ObjectInputValidator.WithArguments<Arguments${i}Validator<${aTypes}, X>, X> flatFromMap(Function${i}<${rSuper}, ? extends Validated<? extends X>> f) {
					return ObjectInputValidator.WithArguments.of(
							ObjectInputValidator.flatOf(List.of(${parts}), values -> f.apply(${casts})),
							this.flatApply(f),
							(validator, constraints) -> ArgumentsValidators.constrained(validator, constraints));
				}

				/**
				 * Builds a validator that reads the added arguments from an object of the given
				 * reader, such as a node of the tree model of a JSON library, by their names and
				 * creates the result with the given function. The tree is read as it is, without
				 * being copied to a map.
				 *
				 * <p>
				 * This is {@code fromMap(f).readingWith(reader)}: the rules are those of
				 * {@link #fromMap}, and the reader is applied to the nested validators too, whatever
				 * input they were built for.
				 * @param <N> the type of the nodes
				 * @param <X> type of the result
				 * @param reader the reader of the nodes
				 * @param f function that creates the result from the validated values
				 * @return a new validator of a node
				 * @throws IllegalStateException if an argument has no name, or if its input type is
				 * unknown
				 * @throws UnsupportedOperationException if a nested validator does not know its input
				 * type
				 * @since 0.18.0
				 * @see ValueValidator#readingWith(InputReader)
				 */
				public <N, X extends @Nullable Object> ValueValidator<N, X> from(InputReader<N> reader, Function${i}<${rSuper}, ? extends X> f) {
					return this.<X>fromMap(f).readingWith(reader);
				}
				""", "i", c.i, "aTypes", c.aTypes, "rSuper", c.rSuper, "parts", parts, "casts", casts));
		if (c.track.reversible) {
			terminals.append(reversibleTerminals(c));
		}
		if (c.i == 1) {
			terminals.append(singleTerminals(c));
		}
		return terminals.toString();
	}

	private static String reversibleTerminals(BuilderContext c) {
		String accessorParams = join(1, c.i, j -> "Function<? super X, ? extends R" + j + "> accessor" + j);
		String accessorDocs = joinLines(1, c.i,
				j -> "\t * @param accessor" + j + " returns the validated value of the argument at position " + j
						+ " from\n\t * the result");
		String parts = join(1, c.i, j -> "this.d" + j + ".part(" + j + ", accessor" + j + ")");
		String casts = join(1, c.i, j -> "(R" + j + ") values.get(" + (j - 1) + ")");
		return tpl("""
				/**
				 * Builds a {@link ObjectInputValidator.Reversible} that reads the added arguments
				 * like {@link #fromMap} and also writes the result back as the map that it is read
				 * from, with {@link ObjectInputValidator.Reversible#toMap(Object) toMap}. Each
				 * accessor returns the validated value of the argument at its position from the
				 * result, so a record is given its constructor and its accessors:
				 *
				 * <pre>{@code
				 * ObjectInputValidator.Reversible<User> validator = Yavi.reversibleSchema()
				 *     ._string("name", c -> c.notBlank())
				 *     ._integer("age").optional()
				 *     .fromMapReversible(User::new, User::name, User::age);
				 * validator.toMap(new User("Taro", Optional.empty())); // {name=Taro, age=null}
				 * }</pre>
				 *
				 * <p>
				 * Every argument of this builder can be written back, because only an argument of
				 * constraints or of a {@link ReversibleValueValidator} can be added to it. What is
				 * written for an argument is stated in {@link ObjectInputValidator.Reversible}.
				 *
				 * <p>
				 * The returned validator also gives the validator of typed arguments of the same
				 * schema with {@link ObjectInputValidator.Reversible.WithArguments#toArgumentsValidator()},
				 * which is what {@link #apply} builds with the same function.
				 * @param <X> type of the result
				 * @param f function that creates the result from the validated values
				${accessorDocs}
				 * @return a new object input validator that also writes the result back and gives
				 * the validator of typed arguments
				 * @throws IllegalStateException as {@link #fromMap} does
				 * @throws IllegalArgumentException as {@link #fromMap} does
				 * @since 0.18.0
				 */
				@SuppressWarnings("unchecked")
				public <X> ObjectInputValidator.Reversible.WithArguments<Arguments${i}Validator<${aTypes}, X>, X> fromMapReversible(Function${i}<${rSuper}, ? extends X> f, ${accessorParams}) {
					return ObjectInputValidator.Reversible.WithArguments.of(
							ObjectInputValidator.ofReversible(List.of(${parts}), values -> f.apply(${casts})),
							this.apply(f),
							(validator, constraints) -> ArgumentsValidators.constrained(validator, constraints));
				}

				/**
				 * Builds a {@link ObjectInputValidator.Reversible} like {@link #fromMapReversible}
				 * that creates the result with the given function that can fail, as
				 * {@link #flatFromMap} does.
				 *
				 * <p>
				 * The returned validator also gives the validator of typed arguments of the same
				 * schema with {@link ObjectInputValidator.Reversible.WithArguments#toArgumentsValidator()},
				 * which is what {@link #flatApply} builds with the same function.
				 * @param <X> type of the result
				 * @param f function that creates the result from the validated values or reports
				 * violations
				${accessorDocs}
				 * @return a new object input validator that also writes the result back and gives
				 * the validator of typed arguments
				 * @throws IllegalStateException as {@link #fromMap} does
				 * @throws IllegalArgumentException as {@link #fromMap} does
				 * @since 0.18.0
				 */
				@SuppressWarnings("unchecked")
				public <X> ObjectInputValidator.Reversible.WithArguments<Arguments${i}Validator<${aTypes}, X>, X> flatFromMapReversible(Function${i}<${rSuper}, ? extends Validated<? extends X>> f, ${accessorParams}) {
					return ObjectInputValidator.Reversible.WithArguments.of(
							ObjectInputValidator.flatOfReversible(List.of(${parts}), values -> f.apply(${casts})),
							this.flatApply(f),
							(validator, constraints) -> ArgumentsValidators.constrained(validator, constraints));
				}
				""", "i", c.i, "aTypes", c.aTypes, "rSuper", c.rSuper, "accessorDocs", accessorDocs, "accessorParams",
				accessorParams, "parts", parts, "casts", casts);
	}

	private static String singleTerminals(BuilderContext c) {
		StringBuilder terminals = new StringBuilder("""
				/**
				 * Builds a {@link ObjectInputValidator} that reads the added argument like
				 * {@link #fromMap(Function1)} and returns its validated value as the result, as
				 * {@link #get()} does for a typed argument. This is how one property is defined once,
				 * with its constraints and its modifiers, and embedded in several schemas:
				 *
				 * <pre>{@code
				 * ObjectInputValidator<String> passwordSchema = Yavi.schema()
				 *     ._string("password", c -> c.greaterThanOrEqual(8)).withheld()
				 *     .fromMap();
				 *
				 * Yavi.schema()._string("name")._embedded(passwordSchema).fromMap(Signup::new);
				 * Yavi.schema()._string("name")._embedded(passwordSchema).optional().fromMap(Edit::new);
				 * }</pre>
				 *
				 * <p>
				 * The returned validator also gives the validator of typed arguments of the same
				 * schema with {@link ObjectInputValidator.WithArguments#toArgumentsValidator()},
				 * which is {@link #get()}.
				 * @return a new object input validator of the validated value of the argument, which
				 * also gives the validator of typed arguments
				 * @throws IllegalStateException as {@link #fromMap(Function1)} does
				 * @since 0.18.0
				 */
				public ObjectInputValidator.WithArguments<Arguments1Validator<A1, R1>, R1> fromMap() {
					return this.<R1>fromMap(value -> value);
				}
				""");
		if (c.track.reversible) {
			terminals.append("""

					/**
					 * Builds a {@link ObjectInputValidator.Reversible} that reads the added argument
					 * like {@link #fromMapReversible(Function1, Function)} and returns its validated
					 * value as the result, which is also the value that is written back. This is how
					 * one property is defined once and embedded in several schemas, as
					 * {@link #fromMap()} states.
					 *
					 * <p>
					 * The returned validator also gives the validator of typed arguments of the same
					 * schema with
					 * {@link ObjectInputValidator.Reversible.WithArguments#toArgumentsValidator()},
					 * which is {@link #get()}.
					 * @return a new object input validator of the validated value of the argument that
					 * also writes it back and gives the validator of typed arguments
					 * @throws IllegalStateException as {@link #fromMap(Function1)} does
					 * @since 0.18.0
					 */
					public ObjectInputValidator.Reversible.WithArguments<Arguments1Validator<A1, R1>, R1> fromMapReversible() {
						return this.<R1>fromMapReversible(value -> value, value -> value);
					}
					""");
		}
		return terminals.toString();
	}

	private static String argumentMethods(BuilderContext c) {
		StringBuilder methods = new StringBuilder();
		for (ScalarArg arg : SCALAR_ARGS) {
			if (arg.method.equals("float")) {
				methods.append(enumMethods(c));
			}
			if (arg.method.equals("offsetDateTime")) {
				methods.append(objectClassMethods(c));
			}
			methods.append(scalarMethods(c, arg));
		}
		methods.append(stringObjectMethods(c));
		methods.append(propertyMethods(c));
		methods.append(listMethods(c));
		methods.append(mapMethods(c));
		methods.append(embeddedMethods(c));
		methods.append(restMethods(c));
		return methods.toString();
	}

	private static boolean usesConversions(BuilderContext c) {
		return !c.track.reversible || c.i == 0;
	}

	private static String article(String type) {
		return type.equals("Instant") || type.equals("Integer") || type.equals("OffsetDateTime") ? "an" : "a";
	}

	private static String scalarMethods(BuilderContext c, ScalarArg s) {
		String conversionArg = usesConversions(c) ? ", UntypedConversions." + s.conversion() : "";
		StringBuilder result = new StringBuilder();
		result.append(tpl("""
				/**
				 * Adds the next argument, validated as ${article} {@code ${type}} by the given value
				 * validator.
				 *
				 * <p>
				 * The validator defines both the validation and the result type of the
				 * argument, so {@code validator} also provides the argument name and its
				 * violations.
				 * @param <T> type of the value produced by {@code validator}
				 * @param validator value validator for the argument
				 * @return a builder for the next argument
				 * @since 0.14.0
				 */
				public <T extends @Nullable Object> ${nextClass}.Added<${prevA}${type}, ${prevR}T> _${method}(${valueValidator}<${type}, T> validator) {
					return new ${nextClass}.Added<>(${prevDefs}${definition}.value(${type}.class${conversionArg}, validator));
				}

				/**
				 * Adds the next argument, validated by the given value validator that accepts
				 * {@code null}.
				 *
				 * <p>
				 * This is {@link #_${method}(${valueValidator})} for a validator that is known by its
				 * type to accept {@code null}: the returned builder offers {@code required()}
				 * and {@code rejectingNull()}, and no modifier that would accept {@code null}
				 * again.
				 * @param <T> type of the value produced by {@code validator}
				 * @param validator value validator for the argument, which accepts {@code null}
				 * @return a builder for the next argument
				 * @since 0.18.0
				 */
				public <T extends @Nullable Object> ${nextClass}.AddedNullAccepting<${prevA}${type}, ${prevR}T> _${method}(${nullAccepting}<${type}, T> validator) {
					return new ${nextClass}.AddedNullAccepting<>(${prevDefs}${definition}.value(${type}.class${conversionArg}, validator));
				}

				""", "nextClass", c.nextClass, "prevA", c.prevA, "prevR", c.prevR, "type", s.type(), "method",
				s.method(), "valueValidator", c.track.valueValidator, "prevDefs", c.prevDefinitions, "definition",
				c.track.definition, "conversionArg", conversionArg, "nullAccepting", c.track.nullAccepting,
				"article", article(s.type())));
		if (s.type().equals("String")) {
			result.append(tpl("""
					/**
					 * Adds the next argument as a {@code String} with the given name and configured
					 * constraints.
					 *
					 * <p>
					 * Violations use {@code name} as the property name and the message ids of
					 * {@link CharSequenceConstraint}, for example {@code charSequence.notBlank}. A {@code null} value is
					 * a violation: the one of a constraint that rejects it, or else {@code object.notNull}.
					 *
					 * <p>
					 * The value can be transformed before it is constrained with the transforms of
					 * {@link StringValueConstraint}, for example
					 * {@code c -> c.trim().toLowerCase().notBlank().email()}. The constraints and the
					 * validated value of the argument see the transformed value.
					 * @param name the property name used in violation names and messages
					 * @param constraints function that configures the transforms and the constraints
					 * @return a builder for the next argument
					 * @since 0.14.0
					 */
					public ${nextClass}.Added<${prevA}String, ${prevR}String> _string(String name,
							Function<? super StringValueConstraint<Arguments1<String>>, ? extends CharSequenceConstraint<Arguments1<String>, String>> constraints) {
						return new ${nextClass}.Added<>(${prevDefs}${definition}.value(name, String.class${conversionArg}, StringValidatorBuilder.of(name, constraints).build()));
					}

					/**
					 * Adds the next argument as a {@code String} with the given name and no
					 * constraints.
					 *
					 * <p>
					 * Without constraints every value other than {@code null} is accepted.
					 * {@code name} is recorded as the property name of the argument.
					 * @param name the property name recorded for the argument
					 * @return a builder for the next argument
					 * @since 0.14.0
					 */
					public ${nextClass}.Added<${prevA}String, ${prevR}String> _string(String name) {
						return this._string(name, Function.identity());
					}

					""", "nextClass", c.nextClass, "prevA", c.prevA, "prevR", c.prevR, "prevDefs",
					c.prevDefinitions, "definition", c.track.definition, "conversionArg", conversionArg, "article",
					article(s.type())));
		}
		else {
			result.append(tpl("""
					/**
					 * Adds the next argument as ${article} {@code ${type}} with the given name and configured
					 * constraints.
					 *
					 * <p>
					 * Violations use {@code name} as the property name and the message ids of
					 * {@link ${constraint}}, for example {@code ${example}}. A {@code null} value is
					 * a violation: the one of a constraint that rejects it, or else {@code object.notNull}.
					 * @param name the property name used in violation names and messages
					 * @param constraints function that configures the constraints
					 * @return a builder for the next argument
					 * @since 0.14.0
					 */
					public ${nextClass}.Added<${prevA}${type}, ${prevR}${type}> _${method}(String name,
							Function<${constraint}<Arguments1<${type}>>, ${constraint}<Arguments1<${type}>>> constraints) {
						return new ${nextClass}.Added<>(${prevDefs}${definition}.value(name, ${type}.class${conversionArg}, ${type}ValidatorBuilder.of(name, constraints).build()));
					}

					/**
					 * Adds the next argument as ${article} {@code ${type}} with the given name and no
					 * constraints.
					 *
					 * <p>
					 * Without constraints every value other than {@code null} is accepted.
					 * {@code name} is recorded as the property name of the argument.
					 * @param name the property name recorded for the argument
					 * @return a builder for the next argument
					 * @since 0.14.0
					 */
					public ${nextClass}.Added<${prevA}${type}, ${prevR}${type}> _${method}(String name) {
						return this._${method}(name, Function.identity());
					}

					""", "nextClass", c.nextClass, "prevA", c.prevA, "prevR", c.prevR, "type", s.type(), "method",
					s.method(), "constraint", s.constraint(), "example", s.example(), "prevDefs", c.prevDefinitions,
					"definition", c.track.definition, "conversionArg", conversionArg, "article", article(s.type())));
		}
		return result.toString();
	}

	private static String enumMethods(BuilderContext c) {
		String enumConversion = usesConversions(c) ? ", UntypedConversions.toEnum(type)" : "";
		return tpl("""
				/**
				 * Adds the next argument, validated as an enum constant by the given value
				 * validator.
				 *
				 * <p>
				 * The validator defines both the validation and the result type of the
				 * argument, so {@code validator} also provides the argument name and its
				 * violations.
				 * @param <E> the enum type of the argument
				 * @param <T> type of the value produced by {@code validator}
				 * @param validator value validator for the argument
				 * @return a builder for the next argument
				 * @since 0.14.0
				 */
				public <E extends Enum<E>, T extends @Nullable Object> ${nextClass}.Added<${prevA}E, ${prevR}T> _enum(${valueValidator}<E, T> validator) {
					return new ${nextClass}.Added<>(${prevDefs}${definition}.value(Enum.class, validator));
				}

				/**
				 * Adds the next argument, validated by the given value validator that accepts
				 * {@code null}.
				 *
				 * <p>
				 * This is {@link #_enum(${valueValidator})} for a validator that is known by its
				 * type to accept {@code null}: the returned builder offers {@code required()}
				 * and {@code rejectingNull()}, and no modifier that would accept {@code null}
				 * again.
				 * @param <E> the enum type of the argument
				 * @param <T> type of the value produced by {@code validator}
				 * @param validator value validator for the argument, which accepts {@code null}
				 * @return a builder for the next argument
				 * @since 0.18.0
				 */
				public <E extends Enum<E>, T extends @Nullable Object> ${nextClass}.AddedNullAccepting<${prevA}E, ${prevR}T> _enum(${nullAccepting}<E, T> validator) {
					return new ${nextClass}.AddedNullAccepting<>(${prevDefs}${definition}.value(Enum.class, validator));
				}

				/**
				 * Adds the next argument as a constant of the given enum type with the given name
				 * and configured constraints.
				 *
				 * <p>
				 * The argument knows its enum type: its description holds the constants, and
				 * {@code fromMap} reads it from the name of a constant.
				 * @param <E> the enum type of the argument
				 * @param name the property name used in violation names and messages
				 * @param type the enum type of the argument
				 * @param constraints function that configures the constraints
				 * @return a builder for the next argument
				 * @since 0.18.0
				 */
				public <E extends Enum<E>> ${nextClass}.Added<${prevA}E, ${prevR}E> _enum(String name, Class<E> type,
						Function<EnumConstraint<Arguments1<E>, E>, EnumConstraint<Arguments1<E>, E>> constraints) {
					return new ${nextClass}.Added<>(${prevDefs}${definition}.value(name, type${enumConversion}, EnumValidatorBuilder.of(name, type, constraints).build()));
				}

				/**
				 * Adds the next argument as a constant of the given enum type with the given name
				 * and no constraints.
				 *
				 * <p>
				 * Without constraints every value other than {@code null} is accepted.
				 * @param <E> the enum type of the argument
				 * @param name the property name recorded for the argument
				 * @param type the enum type of the argument
				 * @return a builder for the next argument
				 * @since 0.18.0
				 * @see #_enum(String, Class, Function)
				 */
				public <E extends Enum<E>> ${nextClass}.Added<${prevA}E, ${prevR}E> _enum(String name, Class<E> type) {
					return this._enum(name, type, Function.identity());
				}

				""", "nextClass", c.nextClass, "prevA", c.prevA, "prevR", c.prevR, "valueValidator",
				c.track.valueValidator, "prevDefs", c.prevDefinitions, "definition", c.track.definition,
				"nullAccepting", c.track.nullAccepting, "enumConversion", enumConversion);
	}

	private static String objectClassMethods(BuilderContext c) {
		return tpl("""
				/**
				 * Adds the next argument, validated as an object by the given value
				 * validator.
				 *
				 * <p>
				 * The validator defines both the validation and the result type of the
				 * argument, so {@code validator} also provides the argument name and its
				 * violations.
				 * @param <T1> type of the value validated by {@code validator}
				 * @param <T2> type of the value produced by {@code validator}
				 * @param validator value validator for the argument
				 * @return a builder for the next argument
				 * @since 0.14.0
				 */
				public <T1, T2 extends @Nullable Object> ${nextClass}.Added<${prevA}T1, ${prevR}T2> _object(${valueValidator}<T1, T2> validator) {
					return new ${nextClass}.Added<>(${prevDefs}${definition}.value(Object.class, validator));
				}

				/**
				 * Adds the next argument, validated by the given value validator that accepts
				 * {@code null}.
				 *
				 * <p>
				 * This is {@link #_object(${valueValidator})} for a validator that is known by its
				 * type to accept {@code null}: the returned builder offers {@code required()}
				 * and {@code rejectingNull()}, and no modifier that would accept {@code null}
				 * again.
				 * @param <T1> type of the value validated by {@code validator}
				 * @param <T2> type of the value produced by {@code validator}
				 * @param validator value validator for the argument, which accepts {@code null}
				 * @return a builder for the next argument
				 * @since 0.18.0
				 */
				public <T1, T2 extends @Nullable Object> ${nextClass}.AddedNullAccepting<${prevA}T1, ${prevR}T2> _object(${nullAccepting}<T1, T2> validator) {
					return new ${nextClass}.AddedNullAccepting<>(${prevDefs}${definition}.value(Object.class, validator));
				}

				/**
				 * Adds the next argument as an object of the given type with the given name and
				 * configured constraints.
				 *
				 * <p>
				 * The argument knows its type, so {@code fromMap} can read it: the value in the map
				 * must be an instance of the type or represent it. Give {@code Object.class} to take
				 * any value as it is. A type that has no class literal, such as
				 * {@code List<String>}, is added with a value validator:
				 * {@code _object(Yavi.<List<String>>_object(name, constraints))}.
				 * @param <T> type of the argument
				 * @param name the property name used in violation names and messages
				 * @param type the type of the argument
				 * @param constraints function that configures the constraints
				 * @return a builder for the next argument
				 * @since 0.18.0
				 */
				public <T> ${nextClass}.Added<${prevA}T, ${prevR}T> _object(String name, Class<T> type,
						Function<ObjectConstraint<Arguments1<T>, T>, ObjectConstraint<Arguments1<T>, T>> constraints) {
					return new ${nextClass}.Added<>(${prevDefs}${definition}.value(name, type, ObjectValidatorBuilder.of(name, type, constraints).build()));
				}

				/**
				 * Adds the next argument as an object of the given type with the given name and no
				 * constraints.
				 *
				 * <p>
				 * Without constraints every value other than {@code null} is accepted.
				 * @param <T> type of the argument
				 * @param name the property name recorded for the argument
				 * @param type the type of the argument
				 * @return a builder for the next argument
				 * @since 0.18.0
				 * @see #_object(String, Class, Function)
				 */
				public <T> ${nextClass}.Added<${prevA}T, ${prevR}T> _object(String name, Class<T> type) {
					return this._object(name, type, Function.identity());
				}

				""", "nextClass", c.nextClass, "prevA", c.prevA, "prevR", c.prevR, "valueValidator",
				c.track.valueValidator, "prevDefs", c.prevDefinitions, "definition", c.track.definition,
				"nullAccepting", c.track.nullAccepting);
	}

	private static String stringObjectMethods(BuilderContext c) {
		return tpl("""
				/**
				 * Adds the next argument as a nested object with the given name, validated by the
				 * given value validator.
				 *
				 * <p>
				 * The violations of {@code validator} are located under {@code name}: a violation
				 * named {@code street} is reported as {@code name.street} with the corresponding
				 * {@link am.ik.yavi.core.ConstraintViolation#path() path}. The validator of a single
				 * value is used under {@code name} instead of the name it was built with, as
				 * {@link ValueValidator#named(String)} states, so that the rule of a value is
				 * defined once: {@code _object("backupEmail", emailValidator)}. A {@code null} value
				 * is rejected with {@code object.notNull} unless {@code optional()},
				 * {@code nullable()} or {@code defaultValue} is applied to the argument, or to
				 * {@code validator} itself.
				 * @param <T1> type of the value validated by {@code validator}
				 * @param <T2> type of the value produced by {@code validator}
				 * @param name the property name that prefixes the violations of {@code validator}
				 * @param validator value validator for the nested object
				 * @return a builder for the next argument
				 * @since 0.18.0
				 */
				public <T1, T2 extends @Nullable Object> ${nextClass}.Added<${prevA}T1, ${prevR}T2> _object(String name, ${valueValidator}<T1, T2> validator) {
					return new ${nextClass}.Added<>(${prevDefs}${definition}.object(name, validator));
				}

				/**
				 * Adds the next argument as a nested object with the given name, validated by the
				 * given value validator that accepts {@code null}.
				 *
				 * <p>
				 * This is {@link #_object(String, ${valueValidator})} for a validator that is known by
				 * its type to accept {@code null}: {@code null} is given to {@code validator}, which
				 * decides what it produces, and the violations of any other value are located under
				 * {@code name}. The returned builder offers {@code required()} and
				 * {@code rejectingNull()}, and no modifier that would accept {@code null} again.
				 *
				 * <pre>{@code
				 * ._object("address", addressValidator.nullable())
				 * }</pre>
				 * @param <T1> type of the value validated by {@code validator}
				 * @param <T2> type of the value produced by {@code validator}
				 * @param name the property name that prefixes the violations of {@code validator}
				 * @param validator value validator for the nested object, which accepts {@code null}
				 * @return a builder for the next argument
				 * @since 0.18.0
				 */
				public <T1, T2 extends @Nullable Object> ${nextClass}.AddedNullAccepting<${prevA}T1, ${prevR}T2> _object(String name, ${nullAccepting}<T1, T2> validator) {
					return new ${nextClass}.AddedNullAccepting<>(${prevDefs}${definition}.object(name, validator));
				}

				""", "nextClass", c.nextClass, "prevA", c.prevA, "prevR", c.prevR, "valueValidator",
				c.track.valueValidator, "prevDefs", c.prevDefinitions, "definition", c.track.definition,
				"nullAccepting", c.track.nullAccepting);
	}

	private static String propertyMethods(BuilderContext c) {
		return tpl("""
				/**
				 * Adds the next argument as a property named by the given constraint metadata and
				 * validated by the given value validator.
				 *
				 * <p>
				 * The name of the argument is {@link ConstraintMeta#name()} of {@code meta}, which is
				 * the key that {@code fromMap} reads and the name of its violations. {@code meta}
				 * must name one property: a composed path that names several properties is rejected
				 * with {@link IllegalArgumentException}, because a schema property is a flat key of
				 * the input map. Define the parent object with {@code _object(...)} and the property
				 * in its validator instead. The type of {@code meta} is checked against the type of
				 * the value produced by {@code validator}: a validator whose validated value has
				 * another type does not compile. The violations of {@code validator} are located
				 * under the name, as they are with {@link #_object(String, ${valueValidator})}. A
				 * {@code null} value is rejected with {@code object.notNull} unless
				 * {@code optional()}, {@code nullable()} or {@code defaultValue} is applied to the
				 * argument, or to {@code validator} itself.
				 * @param <T1> type of the value validated by {@code validator}
				 * @param <T2> type of the value produced by {@code validator}
				 * @param meta constraint metadata of the property
				 * @param validator value validator for the property
				 * @return a builder for the next argument
				 * @since 0.19.0
				 */
				public <T1, T2 extends @Nullable Object> ${nextClass}.Added<${prevA}T1, ${prevR}T2> _property(
						ConstraintMeta<?, ? extends T2> meta, ${valueValidator}<T1, T2> validator) {
					return new ${nextClass}.Added<>(${prevDefs}${definition}.object(ArgumentDefinition.propertyName(meta), validator));
				}

				/**
				 * Adds the next argument as a property named by the given constraint metadata and
				 * validated by the given value validator that accepts {@code null}.
				 *
				 * <p>
				 * {@code meta} must name one property, as
				 * {@link #_property(ConstraintMeta, ${valueValidator})} states. This is
				 * {@link #_property(ConstraintMeta, ${valueValidator})} for a validator that is
				 * known by its type to accept {@code null}: the returned builder offers
				 * {@code required()} and {@code rejectingNull()}, and no modifier that would accept
				 * {@code null} again.
				 * @param <T1> type of the value validated by {@code validator}
				 * @param <T2> type of the value produced by {@code validator}
				 * @param meta constraint metadata of the property
				 * @param validator value validator for the property, which accepts {@code null}
				 * @return a builder for the next argument
				 * @since 0.19.0
				 */
				public <T1, T2 extends @Nullable Object> ${nextClass}.AddedNullAccepting<${prevA}T1, ${prevR}T2> _property(
						ConstraintMeta<?, ? extends T2> meta, ${nullAccepting}<T1, T2> validator) {
					return new ${nextClass}.AddedNullAccepting<>(${prevDefs}${definition}.object(ArgumentDefinition.propertyName(meta), validator));
				}

				""", "nextClass", c.nextClass, "prevA", c.prevA, "prevR", c.prevR, "valueValidator",
				c.track.valueValidator, "prevDefs", c.prevDefinitions, "definition", c.track.definition,
				"nullAccepting", c.track.nullAccepting);
	}

	private static String listMethods(BuilderContext c) {
		return tpl("""
				/**
				 * Adds the next argument as a {@code List} with the given name whose elements are
				 * validated by the given value validator.
				 *
				 * <p>
				 * Every element is validated and the violations of all elements are accumulated. The
				 * violations of the element at position {@code i} are located under
				 * {@code name[i]}: a violation named {@code street} is reported as
				 * {@code name[i].street}, and one with an empty name on the element itself as
				 * {@code name[i]}. A {@code null} list is rejected with
				 * {@code object.notNull} unless {@code optional()}, {@code nullable()} or
				 * {@code defaultValue} is applied to the argument.
				 * @param <E> type of the elements validated by {@code elementValidator}
				 * @param <T> type of the values produced by {@code elementValidator}
				 * @param name the property name that prefixes the violations of the elements
				 * @param elementValidator value validator for each element
				 * @return a builder for the next argument, which can be told to read the list from
				 * text with {@code splitBy}
				 * @since 0.18.0
				 */
				public <E, T extends @Nullable Object> ${nextClass}.KeyedList<${prevA}E, ${prevR}T> _list(String name, ${valueValidator}<E, T> elementValidator) {
					return new ${nextClass}.KeyedList<>(${prevDefs}${definition}.list(name, elementValidator, ContainerConstraints.none()));
				}

				/**
				 * Adds the next argument as a {@code List} with the given name whose elements are
				 * validated by the given value validator and which satisfies the given constraints.
				 *
				 * <p>
				 * The elements are validated like {@link #_list(String, ${valueValidator})} does. The
				 * constraints are checked on the list of the validated elements, only when every
				 * element is valid, and their violations are reported on {@code name}.
				 *
				 * <pre>{@code
				 * ._list("tags", Yavi._string(c -> c.trim().notBlank()), c -> c.notEmpty().lessThanOrEqual(10).unique())
				 * }</pre>
				 * @param <E> type of the elements validated by {@code elementValidator}
				 * @param <T> type of the values produced by {@code elementValidator}
				 * @param name the property name of the list
				 * @param elementValidator value validator for each element
				 * @param constraints function that configures the constraints of the list
				 * @return a builder for the next argument, which can be told to read the list from
				 * text with {@code splitBy}
				 * @since 0.18.0
				 */
				public <E, T extends @Nullable Object> ${nextClass}.KeyedList<${prevA}E, ${prevR}T> _list(String name, ${valueValidator}<E, T> elementValidator,
						Function<CollectionConstraint<Arguments1<List<T>>, List<T>, T>, CollectionConstraint<Arguments1<List<T>>, List<T>, T>> constraints) {
					return new ${nextClass}.KeyedList<>(${prevDefs}${definition}.list(name, elementValidator, ContainerConstraints.ofList(constraints)));
				}

				""", "nextClass", c.nextClass, "prevA", c.prevA, "prevR", c.prevR, "valueValidator",
				c.track.valueValidator, "prevDefs", c.prevDefinitions, "definition", c.track.definition);
	}

	private static String mapMethods(BuilderContext c) {
		return tpl("""
				/**
				 * Adds the next argument as a {@code Map} with the given name whose values are
				 * validated by the given value validator.
				 *
				 * <p>
				 * Every value is validated and the violations of all values are accumulated. The
				 * violations of the value for the key {@code key} are located under
				 * {@code name.key}; give {@code valueValidator} an empty name to report a violation
				 * on the value itself. A {@code null} map is rejected with {@code object.notNull}
				 * unless {@code optional()}, {@code nullable()} or {@code defaultValue} is applied
				 * to the argument.
				 * @param <V> type of the values validated by {@code valueValidator}
				 * @param <T> type of the values produced by {@code valueValidator}
				 * @param name the property name that prefixes the violations of the values
				 * @param valueValidator value validator for each value
				 * @return a builder for the next argument
				 * @since 0.18.0
				 */
				public <V, T extends @Nullable Object> ${nextClass}.Added<${prevA}Map<String, ? extends @Nullable V>, ${prevR}Map<String, T>> _map(String name, ${valueValidator}<V, T> valueValidator) {
					return new ${nextClass}.Added<>(${prevDefs}${definition}.map(name, valueValidator, ContainerConstraints.none()));
				}

				/**
				 * Adds the next argument as a {@code Map} with the given name whose values are
				 * validated by the given value validator and which satisfies the given constraints.
				 *
				 * <p>
				 * The values are validated like {@link #_map(String, ${valueValidator})} does. The
				 * constraints are checked on the map of the validated values, only when every value
				 * is valid, and their violations are reported on {@code name}.
				 *
				 * <pre>{@code
				 * ._map("prices", Yavi._bigDecimal(c -> c.positive()), c -> c.notEmpty())
				 * }</pre>
				 * @param <V> type of the values validated by {@code valueValidator}
				 * @param <T> type of the values produced by {@code valueValidator}
				 * @param name the property name of the map
				 * @param valueValidator value validator for each value
				 * @param constraints function that configures the constraints of the map
				 * @return a builder for the next argument
				 * @since 0.18.0
				 */
				public <V, T extends @Nullable Object> ${nextClass}.Added<${prevA}Map<String, ? extends @Nullable V>, ${prevR}Map<String, T>> _map(String name, ${valueValidator}<V, T> valueValidator,
						Function<MapConstraint<Arguments1<Map<String, T>>, String, T>, MapConstraint<Arguments1<Map<String, T>>, String, T>> constraints) {
					return new ${nextClass}.Added<>(${prevDefs}${definition}.map(name, valueValidator, ContainerConstraints.ofMap(constraints)));
				}

				""", "nextClass", c.nextClass, "prevA", c.prevA, "prevR", c.prevR, "valueValidator",
				c.track.valueValidator, "prevDefs", c.prevDefinitions, "definition", c.track.definition);
	}

	private static String embeddedMethods(BuilderContext c) {
		return tpl("""
				/**
				 * Adds the next argument, validated by the given validator of the object that the
				 * other arguments are read from.
				 *
				 * <p>
				 * With {@code fromMap}, the validator reads the same map as the other arguments
				 * instead of the value of a key, and its violations are reported as they are. Its
				 * properties are defined for the built validator, and with {@code optional()},
				 * {@code nullable()} or {@code defaultValue} it is given {@code null} when none of
				 * them has a value; see {@link am.ik.yavi.input.ObjectInputValidator}. With
				 * {@code apply}, the argument is a map validated by the validator.
				 * @param <T> type of the value produced by {@code validator}
				 * @param validator value validator for the map
				 * @return a builder for the next argument
				 * @since 0.18.0
				 */
				public <T extends @Nullable Object> ${nextClass}.Modifiable<${prevA}Map<String, ? extends @Nullable Object>, ${prevR}T> _embedded(${embeddedValidator} validator) {
					return new ${nextClass}.Modifiable<>(${prevDefs}${definition}.embedded(validator));
				}

				""", "nextClass", c.nextClass, "prevA", c.prevA, "prevR", c.prevR, "embeddedValidator",
				c.track.embeddedValidator, "prevDefs", c.prevDefinitions, "definition", c.track.definition);
	}

	private static String restMethods(BuilderContext c) {
		return tpl("""
				/**
				 * Adds the next argument as a {@code Map} of the properties that no other argument
				 * is defined for, whose values are validated by the given value validator.
				 *
				 * <p>
				 * With {@code fromMap}, the argument is read from the keys of the map that neither
				 * an argument nor an embedded validator defines, and it is an empty map if there is
				 * none. The violations of the value for the key {@code key} are located under
				 * {@code key}; give {@code valueValidator} an empty name to report a violation on
				 * the value itself. With {@code apply}, the argument is a map whose values are
				 * validated, and {@code null} is an empty map.
				 *
				 * <p>
				 * The rest is therefore never {@code null}: the returned builder has no
				 * {@code optional()}, {@code nullable()} or {@code defaultValue}, only
				 * {@code recover} to replace the rest when a value is invalid.
				 *
				 * <p>
				 * The rest is the last argument: the returned builder adds no argument, so the rest
				 * is defined once, and the validator that {@code fromMap} creates cannot reject
				 * unknown keys, of which there is none.
				 * @param <V> type of the values validated by {@code valueValidator}
				 * @param <T> type of the values produced by {@code valueValidator}
				 * @param valueValidator value validator for each value
				 * @return a builder for the next argument
				 * @since 0.18.0
				 */
				public <V, T extends @Nullable Object> ${nextClass}.Rest<${prevA}Map<String, ? extends @Nullable V>, ${prevR}Map<String, T>> _rest(${valueValidator}<V, T> valueValidator) {
					return new ${nextClass}.Rest<>(new ${nextClass}<>(${prevDefs}${definition}.rest(valueValidator)));
				}

				/**
				 * Adds the next argument as a {@code Map} of the properties that no other argument
				 * is defined for, whose values are taken as they are.
				 * @return a builder that creates the validator
				 * @since 0.18.0
				 * @see #_rest(${valueValidator})
				 */
				public ${nextClass}.Rest<${prevA}Map<String, ?>, ${prevR}Map<String, @Nullable Object>> _rest() {
					return new ${nextClass}.Rest<>(new ${nextClass}<>(${prevDefs}${definition}.rest()));
				}

				""", "nextClass", c.nextClass, "prevA", c.prevA, "prevR", c.prevR, "valueValidator",
				c.track.valueValidator, "prevDefs", c.prevDefinitions, "definition", c.track.definition);
	}

	private static String builderStages(BuilderContext c) {
		String completeParts = join(1, c.i, j -> "this.builder.d" + j + ".part(" + j + ")");
		String casts = join(1, c.i, j -> "(R" + j + ") values.get(" + (j - 1) + ")");
		String modifierOptional = modifierOptional(c, "Recoverable");
		String modifierNullable = modifierNullable(c, "Recoverable");
		String modifierDefault = modifierDefaultValue(c, c.className);
		String modifierRecover = modifierRecover(c, "Recovered");
		String modifierMessagesKeyed = modifierMessages(c, "Keyed", c.typeUses);
		String modifierMapKeyed = modifierMap(c, "Keyed", false);
		String modifierRequiredMessageKeyed = modifierRequiredMessage(c, "",
				"the last added argument, which it is unless a modifier accepts {@code null}");
		String modifierOptionalKeyed = modifierOptional(c, "KeyedOptional");
		String modifierNullableKeyed = modifierNullable(c, "KeyedRecoverable");
		String modifierDefaultNullAccepting = modifierDefaultValue(c, "NullAccepting");
		String modifierRecoverKeyed = modifierRecover(c, "KeyedRecovered");
		String modifierPresence = modifierPresence(c);
		String modifierRequired = modifierRequired(c);
		String modifierRejectingNull = modifierRejectingNull(c);
		String modifierRequiredMessageAccepting = modifierRequiredMessage(c,
				".withStrictness(ObjectInputValidator.Strictness.REQUIRED)",
				"the key of the last added argument, as {@link #required()} does");
		String modifierMessagesNull = modifierMessages(c, "NullAccepting", c.typeUses);
		String modifierMessagesOptional = modifierMessages(c, "OptionalAccepting", c.typeUses);
		String modifierMessagesAdded = modifierMessages(c, "Added", c.typeUses);
		String modifierMessagesAddedNull = modifierMessages(c, "AddedNullAccepting", c.typeUses);
		String modifierWithheldKeyed = modifierWithheld(c, "Keyed");
		String modifierWithheldNull = modifierWithheld(c, "NullAccepting");
		String modifierMapAdded = modifierMap(c, "Added", true);
		String modifierRecoverClass = modifierRecover(c, c.className);
		String modifierRecoverNull = modifierRecover(c, "NullAccepting");
		String modifierRecoverOptional = modifierRecover(c, "OptionalAccepting");
		String modifierMessagesKeyedList = modifierMessages(c, "KeyedList",
				c.initArguments + "E, " + c.initResults + "T");
		String keyedListDocs = c.i > 1 ? joinLines(1, c.i - 1,
				j -> "\t * @param <A" + j + "> type of argument at position " + j + "\n\t * @param <R" + j
						+ "> type of the validated value of argument at position " + j) : "";
		String splitByStringReturn = c.track.reversible
				? "this.splitBy(Pattern.compile(Pattern.quote(separator)), separator)"
				: "this.splitBy(Pattern.compile(Pattern.quote(separator)))";
		String splitByJavadocExtra = c.track.reversible
				? " A validator built with\n\t\t\t\t\t * {@code fromMapReversible} writes the list back as that text: the texts of the\n\t\t\t\t\t * elements, joined by the separator. An empty list is written as {@code null},\n\t\t\t\t\t * because text without an element is not sent, so it is read back only if the\n\t\t\t\t\t * list accepts {@code null} ({@code defaultValue(List.of())},\n\t\t\t\t\t * {@code nullable()}). An element whose text contains the separator is not read\n\t\t\t\t\t * back as one element."
				: "";
		String splitBySignature = c.track.reversible ? "Pattern, String" : "Pattern";
		String singleComplete = c.i == 1 ? singleCompleteTerminals(c) : "";
		String reversibleComplete = c.track.reversible ? reversibleCompleteTerminals(c) : "";
		String previousBuilderDefinitions = (c.i > 1 ? join(1, c.i - 1, j -> "this.builder.d" + j) + ", " : "")
				+ "this.builder.d" + c.i;

		StringBuilder sb = new StringBuilder();
		sb.append(tpl("""

				/**
				 * The builder after an argument that reads the same map as the other arguments is
				 * added with {@code _embedded}: the modifiers apply to that argument.
				 *
				 * <p>
				 * Each of {@code optional()}, {@code nullable()}, {@code defaultValue},
				 * {@code recover} and {@code recoverWith} decides what {@code null} produces, before
				 * the argument is validated, so only the last one written would. The builders
				 * returned by the modifiers therefore offer only what still has an effect:
				 * {@code recover} after {@code optional()} or {@code nullable()}, to replace an
				 * invalid value with an empty {@code Optional} or {@code null}, and
				 * {@code optional()}, {@code nullable()} or {@code defaultValue} after
				 * {@code recover}, to produce something else than the fallback for {@code null}.
				${stage}
				${modifierOptional}
				${modifierNullable}
				${modifierDefault}
				${modifierRecover}
					}

				""", "stage", stageClass(c, "Modifiable", "final", c.className, "", ""), "modifierOptional",
				modifierOptional, "modifierNullable", modifierNullable, "modifierDefault", modifierDefault,
				"modifierRecover", modifierRecover));
		sb.append(tpl("""
				/**
				 * The builder after {@code optional()} or {@code nullable()} of an argument that is
				 * not read from a key: an invalid value can still be replaced with {@code recover}.
				${stage}
				${modifierRecover}
					}

				""", "stage", stageClass(c, "Recoverable", "final", c.className, "", ""), "modifierRecover",
				modifierRecoverClass));
		sb.append(tpl("""
				/**
				 * The builder after {@code recover} or {@code recoverWith} of an argument that is
				 * not read from a key: what {@code null} produces can still be changed, while an
				 * invalid value is replaced with the fallback.
				${stage}
				${modifierOptional}
				${modifierNullable}
				${modifierDefault}
					}

				""", "stage", stageClass(c, "Recovered", "final", c.className, "", ""), "modifierOptional",
				modifierOptional(c, c.className), "modifierNullable", modifierNullable(c, c.className),
				"modifierDefault", modifierDefaultValue(c, c.className)));
		sb.append(tpl("""
				/**
				 * The builder after an argument that is read from a key is added: the modifiers
				 * apply to that argument. Its absence can be told from {@code null} with
				 * {@link #presence()}, and with {@link NullAccepting#required()} and
				 * {@link NullAccepting#rejectingNull()} once the argument accepts {@code null}.
				 *
				 * <p>
				 * Each of {@code optional()}, {@code nullable()}, {@code defaultValue},
				 * {@code recover} and {@code recoverWith} decides what {@code null} produces, before
				 * the argument is validated, so only the last one written would. The builders
				 * returned by the modifiers therefore offer only what still has an effect:
				 * {@code recover} after {@code optional()} or {@code nullable()}, to replace an
				 * invalid value with an empty {@code Optional} or {@code null}, and
				 * {@code optional()}, {@code nullable()} or {@code defaultValue} after
				 * {@code recover}, to produce something else than the fallback for {@code null}.
				${stage}
				${modifierMessagesKeyed}
				${modifierMapKeyed}
				${modifierRequiredMessageKeyed}
				${modifierOptionalKeyed}
				${modifierNullableKeyed}
				${modifierDefaultNullAccepting}
				${modifierRecoverKeyed}
				${modifierPresence}
					}

				/**
				 * The builder after an argument that is read from a key is added, until a modifier
				 * other than {@code label} and {@code typeMessage} is written: before the other
				 * modifiers of {@link Keyed}, {@link #withheld()} holds the value of the argument
				 * back from what shows the values of an object again. It is said once, so the
				 * builder that it returns does not have it.
				${stageAdded}
				${modifierWithheldKeyed}
				${modifierMessagesAdded}
				${modifierMapAdded}
					}

				""", "stage", stageClass(c, "Keyed", "sealed", c.className, " permits Added", "messages"),
				"modifierMessagesKeyed", modifierMessagesKeyed, "modifierMapKeyed", modifierMapKeyed,
				"modifierRequiredMessageKeyed", modifierRequiredMessageKeyed, "modifierOptionalKeyed",
				modifierOptionalKeyed, "modifierNullableKeyed", modifierNullableKeyed,
				"modifierDefaultNullAccepting", modifierDefaultNullAccepting, "modifierRecoverKeyed",
				modifierRecoverKeyed, "modifierPresence", modifierPresence, "stageAdded",
				stageClass(c, "Added", "sealed", "Keyed", " permits KeyedList", "withholdable"),
				"modifierWithheldKeyed", modifierWithheldKeyed, "modifierMessagesAdded", modifierMessagesAdded,
				"modifierMapAdded", modifierMapAdded));
		sb.append(tpl("""
				/**
				 * The builder after a list that is read from a key is added, until a modifier other
				 * than {@code label} and {@code typeMessage} is written: the modifiers of
				 * {@link Added} apply to the list, and before them {@code splitBy} tells that the
				 * list may be given as one text, such as the request parameter
				 * {@code tags=java,yavi}.
				 *
				${keyedListDocs}
				 * @param <E> type of the elements of the list
				 * @param <T> type of the validated elements of the list
				 * @since 0.18.0
				 */
				public static final class KeyedList<${listTypeDecls}> extends Added<${listTypeUses}> {

					KeyedList(${listCtorParams}) {
						super(${ctorArgs});
					}

				${modifierMessagesKeyedList}

					/**
					 * Reads the last added list also from text whose elements are separated by the
					 * given separator, as {@link #splitBy(${splitBySignature})} states.${splitByJavadocExtra}
					 *
					 * <pre>{@code
					 * ._list("tags", Yavi._string(c -> c.notBlank())).splitBy(",") // tags=java,yavi
					 * }</pre>
					 * @param separator the text that separates the elements, taken literally
					 * @return a builder whose last argument may be given as text
					 * @throws IllegalArgumentException if the separator is empty
					 * @since 0.18.0
					 */
					public Added<${listTypeUses}> splitBy(String separator) {
						return ${splitByStringReturn};
					}

				${splitByPattern}

				}

				""", "keyedListDocs", keyedListDocs, "listTypeDecls", c.listTypeDecls, "listTypeUses",
				c.listTypeUses, "listCtorParams", c.listCtorParams, "ctorArgs", c.ctorArgs,
				"modifierMessagesKeyedList", modifierMessagesKeyedList, "splitBySignature", splitBySignature,
				"splitByJavadocExtra", splitByJavadocExtra, "splitByStringReturn", splitByStringReturn,
				"splitByPattern", c.track.reversible ? splitByPatternReversible(c) : splitByPatternPlain(c)));
		sb.append(tpl("""
				/**
				 * The builder after {@code nullable()} of an argument that is read from a key: an
				 * invalid value can still be replaced with {@code recover}.
				${stage}
				${modifierRecover}
					}

				""", "stage", stageClass(c, "KeyedRecoverable", "final", "NullAccepting", "", ""),
				"modifierRecover", modifierRecoverNull));
		sb.append(tpl("""
				/**
				 * The builder after {@code optional()} of an argument that is read from a key: an
				 * invalid value can still be replaced with {@code recover}.
				${stage}
				${modifierRecover}
					}

				""", "stage", stageClass(c, "KeyedOptional", "final", "OptionalAccepting", "", ""),
				"modifierRecover", modifierRecoverOptional));
		sb.append(tpl("""
				/**
				 * The builder after an argument that is read from a key produces an
				 * {@code Optional}: an absent key and an explicit {@code null}, which are both
				 * accepted, can be told apart with {@link #required()} and {@link #rejectingNull()}.
				 * There is no {@code presence()}, which would wrap the {@code Optional} in a
				 * {@code Presence}: {@code nullable().presence()} gives the three states.
				${stage}
				${modifierMessages}
				${modifierRequired}
				${modifierRequiredMessage}
				${modifierRejectingNull}
					}

				""", "stage", stageClass(c, "OptionalAccepting", "sealed", c.className, " permits KeyedOptional",
				"messages"), "modifierMessages", modifierMessagesOptional, "modifierRequired", modifierRequired,
				"modifierRequiredMessage", modifierRequiredMessageAccepting, "modifierRejectingNull",
				modifierRejectingNull));
		sb.append(tpl("""
				/**
				 * The builder after {@code recover} or {@code recoverWith} of an argument that is
				 * read from a key: what {@code null} produces can still be changed, while an invalid
				 * value is replaced with the fallback.
				${stage}
				${modifierOptional}
				${modifierNullable}
				${modifierDefault}
					}

				""", "stage", stageClass(c, "KeyedRecovered", "final", "NullAccepting", "", ""), "modifierOptional",
				modifierOptional(c, "OptionalAccepting"), "modifierNullable", modifierNullable(c, "NullAccepting"),
				"modifierDefault", modifierDefaultValue(c, "NullAccepting")));
		sb.append(tpl("""
				/**
				 * The builder after an argument that is read from a key accepts {@code null}, with
				 * {@code nullable()}, {@code defaultValue} or {@code recover}, or with a
				 * {@link NullAcceptingValueValidator}: an absent key and an explicit
				 * {@code null}, which are both accepted, can be told apart with {@link #required()},
				 * {@link #rejectingNull()} and {@link #presence()}.
				${stage}
				${modifierMessages}
				${modifierRequired}
				${modifierRequiredMessage}
				${modifierRejectingNull}
				${modifierPresence}
					}

				/**
				 * The builder directly after an argument that is read from a key is added with a
				 * validator that accepts {@code null}: before the modifiers of
				 * {@link NullAccepting}, {@link #withheld()} holds the value of the argument back
				 * from what shows the values of an object again. It is said once, so the builder
				 * that it returns does not have it; {@code label} and {@code typeMessage} return
				 * this builder.
				${stageAddedNull}
				${modifierWithheldNull}
				${modifierMessagesAddedNull}
					}

				""", "stage", stageClass(c, "NullAccepting", "sealed", c.className,
				" permits KeyedRecoverable, KeyedRecovered, AddedNullAccepting", "messages"), "modifierMessages",
				modifierMessagesNull, "modifierRequired", modifierRequired, "modifierRequiredMessage",
				modifierRequiredMessageAccepting, "modifierRejectingNull", modifierRejectingNull,
				"modifierPresence", modifierPresence, "stageAddedNull",
				stageClass(c, "AddedNullAccepting", "final", "NullAccepting", "", "withholdable"),
				"modifierWithheldNull", modifierWithheldNull, "modifierMessagesAddedNull", modifierMessagesAddedNull));
		sb.append(tpl("""
				/**
				 * The builder after the last argument, which {@code _rest} adds: it creates the
				 * validator as {@link ${class}} does and adds no argument, so the rest is defined
				 * once.
				 *
				${typeParamDocs}${rParamDocs}
				 * @since 0.18.0
				 */
				public static sealed class Complete<${typeDecls}> permits Rest {

					final ${class}<${typeUses}> builder;

					Complete(${class}<${typeUses}> builder) {
						this.builder = builder;
					}

					/**
					 * Builds an {@link Arguments${i}Validator} from the added arguments and the given
					 * function, as {@link ${class}#apply} does. The rest is an argument: a map whose
					 * values are validated, and an empty map if it is {@code null}.
					 * @param <X> type of the result
					 * @param f function that creates the result from the validated values
					 * @return a new arguments validator
					 * @throws IllegalArgumentException if two arguments have the same name
					 */
					public <X extends @Nullable Object> Arguments${i}Validator<${aTypes}, X> apply(Function${i}<${rSuper}, ? extends X> f) {
						return this.builder.apply(f);
					}

					/**
					 * Builds an {@link Arguments${i}Validator} from the added arguments and the given
					 * function that can fail, as {@link ${class}#flatApply} does.
					 * @param <X> type of the result
					 * @param f function that creates the result from the validated values or reports
					 * violations
					 * @return a new arguments validator
					 * @throws IllegalArgumentException if two arguments have the same name
					 */
					public <X extends @Nullable Object> Arguments${i}Validator<${aTypes}, X> flatApply(Function${i}<${rSuper}, ? extends Validated<? extends X>> f) {
						return this.builder.flatApply(f);
					}

					/**
					 * Builds a {@link ObjectInputValidator} that reads the added arguments from a
					 * {@code Map<String, Object>}, as {@link ${class}#fromMap} does. The rest is read
					 * from the keys that no other argument defines, so no key is unknown: the
					 * validator has no {@code rejectingUnknownProperties()}.
					 *
					 * <p>
					 * The returned validator also gives the validator of typed arguments of the same
					 * schema with
					 * {@link ObjectInputValidator.WithArgumentsAndRest#toArgumentsValidator()},
					 * which is what {@link #apply} builds with the same function.
					 * @param <X> type of the result
					 * @param f function that creates the result from the validated values
					 * @return a new object input validator that gives the validator of typed arguments
					 * @throws IllegalStateException as {@link ${class}#fromMap} does, and if an
					 * embedded validator does not describe its properties, so that the rest cannot
					 * be told
					 * @throws IllegalArgumentException as {@link ${class}#fromMap} does
					 */
					public <X extends @Nullable Object> ObjectInputValidator.WithArgumentsAndRest<Arguments${i}Validator<${aTypes}, X>, X> fromMap(Function${i}<${rSuper}, ? extends X> f) {
						return ObjectInputValidator.WithArgumentsAndRest.of(
								ObjectInputValidator.of(List.of(${parts}), values -> f.apply(${casts})),
								this.builder.apply(f),
								(validator, constraints) -> ArgumentsValidators.constrained(validator, constraints));
					}

					/**
					 * Builds a {@link ObjectInputValidator} that reads the added arguments like
					 * {@link #fromMap} and creates the result with the given function that can fail,
					 * as {@link ${class}#flatFromMap} does.
					 *
					 * <p>
					 * The returned validator also gives the validator of typed arguments of the same
					 * schema with
					 * {@link ObjectInputValidator.WithArgumentsAndRest#toArgumentsValidator()},
					 * which is what {@link #flatApply} builds with the same function.
					 * @param <X> type of the result
					 * @param f function that creates the result from the validated values or reports
					 * violations
					 * @return a new object input validator that gives the validator of typed arguments
					 * @throws IllegalStateException as {@link #fromMap} does
					 * @throws IllegalArgumentException as {@link #fromMap} does
					 */
					public <X extends @Nullable Object> ObjectInputValidator.WithArgumentsAndRest<Arguments${i}Validator<${aTypes}, X>, X> flatFromMap(Function${i}<${rSuper}, ? extends Validated<? extends X>> f) {
						return ObjectInputValidator.WithArgumentsAndRest.of(
								ObjectInputValidator.flatOf(List.of(${parts}), values -> f.apply(${casts})),
								this.builder.flatApply(f),
								(validator, constraints) -> ArgumentsValidators.constrained(validator, constraints));
					}

					/**
					 * Builds a validator that reads the added arguments from an object of the given
					 * reader, as {@link ${class}#from} does.
					 * @param <N> the type of the nodes
					 * @param <X> type of the result
					 * @param reader the reader of the nodes
					 * @param f function that creates the result from the validated values
					 * @return a new validator of a node
					 * @throws IllegalStateException as {@link #fromMap} does
					 * @throws UnsupportedOperationException if a nested validator does not know its
					 * input type
					 */
					public <N, X extends @Nullable Object> ValueValidator<N, X> from(InputReader<N> reader, Function${i}<${rSuper}, ? extends X> f) {
						return this.builder.from(reader, f);
					}
				${reversibleComplete}${singleComplete}

				}

				/**
				 * The builder after {@code _rest}, which is never {@code null}: the rest can be
				 * replaced with {@code recover} when a value is invalid.
				 *
				${typeParamDocs}${rParamDocs}
				 * @since 0.18.0
				 */
				public static final class Rest<${typeDecls}> extends Complete<${typeUses}> {

					Rest(${class}<${typeUses}> builder) {
						super(builder);
					}

					/**
					 * Produces the given value when a value of the rest is invalid, so that the rest
					 * never fails. With {@code apply}, a {@code null} rest produces it too.
					 * @param fallback the value produced instead of a failure
					 * @return a builder that creates the validator
					 * @throws NullPointerException if {@code fallback} is {@code null}
					 * @see ValueValidator#recover(Object)
					 */
					public Complete<${typeUses}> recover(R${i} fallback) {
						return new Complete<>(new ${class}<>(${previousBuilderDefinitions}.recovering(fallback)));
					}

					/**
					 * Produces the result of the given function when a value of the rest is invalid,
					 * so that the rest never fails. The function is given the violations, and must
					 * not return {@code null}.
					 * @param fallback the function that produces a value from the violations
					 * @return a builder that creates the validator
					 * @see ValueValidator#recoverWith(Function)
					 */
					public Complete<${typeUses}> recoverWith(Function<? super ConstraintViolations, ? extends R${i}> fallback) {
						return new Complete<>(new ${class}<>(${previousBuilderDefinitions}.recoveringWith(fallback)));
					}

				}
				""", "class", c.className, "typeParamDocs", c.typeParamDocs, "rParamDocs", c.rParamDocs,
				"typeDecls", c.typeDecls, "typeUses", c.typeUses, "i", c.i, "aTypes", c.aTypes, "rSuper",
				c.rSuper, "singleComplete", singleComplete, "reversibleComplete", reversibleComplete,
				"previousBuilderDefinitions", previousBuilderDefinitions, "parts", completeParts, "casts", casts));
		return sb.toString();
	}

	private static String stageClass(BuilderContext c, String stage, String modifiers, String extendsClass,
			String permits, String kind) {
		String implementsClause = "";
		if ("messages".equals(kind)) {
			implementsClause = " implements MessageModifiers<" + stage + "<" + c.typeUses + ">>";
		}
		else if ("withholdable".equals(kind)) {
			implementsClause = " implements Withholdable<" + extendsClass + "<" + c.typeUses + ">>";
		}
		return tpl("""
				 *
				 * @param <A1> type of the first argument
				${namedTypeParamDocs}
				 * @param <R1> type of the validated value of the first argument
				${namedRParamDocs}
				 * @since 0.18.0
				 */
				public static ${modifiers} class ${stage}<${typeDecls}> extends ${extendsClass}<${typeUses}>${implementsClause}${permits} {

					${stage}(${ctorParams}) {
						super(${ctorArgs});
					}
				""", "namedTypeParamDocs", extraNamedTypeParamDocs(c), "namedRParamDocs", extraNamedRParamDocs(c),
				"modifiers", modifiers, "stage", stage, "typeDecls", c.typeDecls, "extendsClass", extendsClass,
				"typeUses", c.typeUses, "implementsClause", implementsClause, "permits", permits, "ctorParams",
				c.ctorParams, "ctorArgs", c.ctorArgs);
	}

	private static String extraNamedTypeParamDocs(BuilderContext c) {
		if (c.i <= 1) {
			return "";
		}
		return joinLines(2, c.i, j -> "\t * @param <A" + j + "> type of argument at position " + j);
	}

	private static String extraNamedRParamDocs(BuilderContext c) {
		if (c.i <= 1) {
			return "";
		}
		return joinLines(2, c.i,
				j -> "\t * @param <R" + j + "> type of the validated value of argument at position " + j);
	}

	private static String modifierOptional(BuilderContext c, String stage) {
		return tpl("""

				/**
				 * Accepts a {@code null} value for the last added argument as an absent value.
				 *
				 * <p>
				 * A {@code null} value succeeds with an empty {@link Optional} and the constraints of
				 * the argument, such as {@code notNull()}, are not applied to it. Any other value is
				 * validated as before and wrapped in an {@link Optional}.
				 * @return a builder whose last argument produces an optional value
				 * @since 0.18.0
				 * @see ValueValidator#optional()
				 */
				public ${stage}<${initArguments}A${i}, ${initResults}Optional<@NonNull R${i}>> optional() {
					return new ${stage}<>(${initDefinitions}this.d${i}.asOptional());
				}
				""", "stage", stage, "initArguments", c.initArguments, "initResults", c.initResults, "i", c.i,
				"initDefinitions", c.initDefinitions);
	}

	private static String modifierNullable(BuilderContext c, String stage) {
		return tpl("""

				/**
				 * Accepts a {@code null} value for the last added argument and produces {@code null}
				 * for it.
				 *
				 * <p>
				 * A {@code null} value succeeds with {@code null} and the constraints of the
				 * argument, such as {@code notNull()}, are not applied to it. Any other value is
				 * validated as before. The type of the validated value becomes nullable, so a
				 * nullness checker requires the function given to {@code apply} to accept
				 * {@code null} for this argument.
				 * @return a builder whose last argument accepts {@code null}
				 * @since 0.18.0
				 * @see ValueValidator#nullable()
				 */
				public ${stage}<${initArguments}A${i}, ${initResults}@Nullable R${i}> nullable() {
					return new ${stage}<>(${initDefinitions}this.d${i}.asNullable());
				}
				""", "stage", stage, "initArguments", c.initArguments, "initResults", c.initResults, "i", c.i,
				"initDefinitions", c.initDefinitions);
	}

	private static String modifierDefaultValue(BuilderContext c, String stage) {
		return tpl("""

				/**
				 * Produces the given value when the value of the last added argument is
				 * {@code null}.
				 *
				 * <p>
				 * A {@code null} value succeeds with the default value and the constraints of the
				 * argument are not applied to it; the default value itself is not validated. Any
				 * other value is validated as before.
				 * @param defaultValue the value produced for a {@code null} value
				 * @return a builder whose last argument falls back to the default value
				 * @throws NullPointerException if {@code defaultValue} is {@code null} although the
				 * validated value is never {@code null}, as that of constraints, a list or a map
				 * is; {@code nullable()} is what produces {@code null}
				 * @since 0.18.0
				 * @see ValueValidator#defaultValue(Object)
				 */
				public ${stage}<${typeUses}> defaultValue(R${i} defaultValue) {
					return new ${stage}<>(${initDefinitions}this.d${i}.withDefault(defaultValue));
				}
				""", "stage", stage, "typeUses", c.typeUses, "i", c.i, "initDefinitions", c.initDefinitions);
	}

	private static String modifierRecover(BuilderContext c, String stage) {
		return tpl("""

				/**
				 * Produces the given value when the value of the last added argument is {@code null}
				 * or invalid, so that the argument never fails.
				 *
				 * <p>
				 * A {@code null} value succeeds with the fallback and the constraints of the argument
				 * are not applied to it; the fallback itself is not validated. Every violation of
				 * any other value is replaced with the fallback, including the one of a value read
				 * from a map that does not represent the type of the argument.
				 * @param fallback the value produced instead of a failure
				 * @return a builder whose last argument falls back to the given value
				 * @throws NullPointerException if {@code fallback} is {@code null} although the
				 * validated value is never {@code null}, as that of constraints, a list, a map or
				 * {@code optional()} is; write {@code nullable()} before to recover with
				 * {@code null}
				 * @since 0.18.0
				 * @see ValueValidator#recover(Object)
				 */
				public ${stage}<${typeUses}> recover(R${i} fallback) {
					return new ${stage}<>(${initDefinitions}this.d${i}.recovering(fallback));
				}

				/**
				 * Produces the result of the given function when the value of the last added
				 * argument is {@code null} or invalid, so that the argument never fails.
				 *
				 * <p>
				 * The function is given the violations of the invalid value, and no violation for a
				 * {@code null} value, to which the constraints of the argument are not applied. It
				 * must not return {@code null} for a validated value that is never {@code null},
				 * as that of constraints, a list, a map or {@code optional()} is: the validation
				 * then fails with {@code NullPointerException}. Write {@code nullable()} before to
				 * recover with {@code null}.
				 * @param fallback the function that produces a value from the violations
				 * @return a builder whose last argument falls back to the result of the function
				 * @since 0.18.0
				 * @see ValueValidator#recoverWith(Function)
				 */
				public ${stage}<${typeUses}> recoverWith(Function<? super ConstraintViolations, ? extends R${i}> fallback) {
					return new ${stage}<>(${initDefinitions}this.d${i}.recoveringWith(fallback));
				}
				""", "stage", stage, "typeUses", c.typeUses, "i", c.i, "initDefinitions", c.initDefinitions);
	}

	private static String modifierPresence(BuilderContext c) {
		return tpl("""

				/**
				 * Tells an absent value of the last added argument from {@code null}, which a
				 * partial update such as a PATCH request needs to leave a property unchanged or to
				 * clear it.
				 *
				 * <p>
				 * With {@code fromMap}, an absent key succeeds with {@link Presence.Absent} and
				 * the argument is not validated, so the key is not required. A key that is present
				 * is validated as before, an explicit {@code null} included, and its value is
				 * given as {@link Presence#ofNullable(Object)}: an explicit {@code null} is a
				 * violation unless the argument is {@code nullable()}. An argument that is
				 * {@code optional()} has no {@code presence()}, which would wrap its
				 * {@code Optional}: {@code nullable()} gives the three states.
				 * A parameter with an empty value, which is read as {@code null}, is present.
				 *
				 * <p>
				 * With {@code apply}, the argument is a {@link Presence} that is validated in the
				 * same way. This is the last modifier of an argument: the returned builder has
				 * none, so {@code optional()}, {@code nullable()}, {@code defaultValue} and
				 * {@code recover} are written before it and apply to the value of a key that is
				 * present.
				 * @return a builder whose last argument is a value that may be absent
				 * @since 0.18.0
				 * @see ValueValidator#liftPresence()
				 */
				public ${class}<${initArguments}Presence<? extends A${i}>, ${initResults}Presence<@NonNull R${i}>> presence() {
					return new ${class}<>(${initDefinitions}this.d${i}.withPresence());
				}
				""", "class", c.className, "initArguments", c.initArguments, "initResults", c.initResults, "i", c.i,
				"initDefinitions", c.initDefinitions);
	}

	private static String modifierRequired(BuilderContext c) {
		return tpl("""

				/**
				 * Requires the key of the last added argument although its value may be
				 * {@code null}, for a contract such as "{@code deletedAt} must be sent, as
				 * {@code null} if there is none".
				 *
				 * <pre>{@code
				 * ._instant("deletedAt").nullable().required()
				 * }</pre>
				 *
				 * <p>
				 * With {@code fromMap}, an absent key is rejected with {@code object.required}
				 * and the argument is not validated. A key that is present is validated as
				 * before, so an explicit {@code null} is accepted by {@code optional()},
				 * {@code nullable()}, {@code defaultValue} and {@code recover}, which are written
				 * before this modifier. The argument is described as a
				 * {@link am.ik.yavi.core.ValueDescription.Required}, so its JSON Schema is {@code required} and
				 * allows the type {@code null}. An argument that does not accept {@code null}
				 * requires its key anyway, so its builder does not have this modifier.
				 *
				 * <p>
				 * With {@code apply}, the argument has no absent state and is validated as
				 * before. This is the last modifier of an argument: the returned builder has
				 * none.
				 * @return a builder whose last argument requires its key
				 * @since 0.18.0
				 * @see #rejectingNull()
				 */
				public ${class}<${initArguments}A${i}, ${initResults}R${i}> required() {
					return new ${class}<>(${initDefinitions}this.d${i}.withStrictness(ObjectInputValidator.Strictness.REQUIRED));
				}
				""", "class", c.className, "initArguments", c.initArguments, "initResults", c.initResults, "i", c.i,
				"initDefinitions", c.initDefinitions);
	}

	private static String modifierRejectingNull(BuilderContext c) {
		return tpl("""

				/**
				 * Rejects an explicit {@code null} for the last added argument although its key
				 * may be absent, for a contract such as "{@code bio} may be omitted, and is a
				 * text if it is sent".
				 *
				 * <pre>{@code
				 * ._string("bio").optional().rejectingNull() // Optional.empty() only for an absent key
				 * ._integer("page").defaultValue(1).rejectingNull() // 1 only for an absent key
				 * }</pre>
				 *
				 * <p>
				 * With {@code fromMap}, an explicit {@code null} is rejected with
				 * {@code object.notNull} and the argument is not validated. An absent key is
				 * validated as {@code null}, as before, so it is what {@code optional()},
				 * {@code nullable()}, {@code defaultValue} and {@code recover}, which are written
				 * before this modifier, accept: the empty {@code Optional}, the {@code null} or
				 * the default value of the validated argument stands for an absent key only. The
				 * argument is described as a {@link am.ik.yavi.core.ValueDescription.Presence}, so its JSON
				 * Schema is not {@code required} and does not allow the type {@code null}.
				 * A parameter with an empty value, which is read as {@code null}, is present and
				 * therefore rejected.
				 *
				 * <p>
				 * With {@code apply}, the argument has no absent state and is validated as
				 * before: {@code null} is the absent value. This is the last modifier of an
				 * argument: the returned builder has none. To be given the three states, use
				 * {@code presence()} of an argument that is {@code nullable()}.
				 * @return a builder whose last argument rejects an explicit {@code null}
				 * @since 0.18.0
				 * @see #required()
				 */
				public ${class}<${initArguments}A${i}, ${initResults}R${i}> rejectingNull() {
					return new ${class}<>(${initDefinitions}this.d${i}.withStrictness(ObjectInputValidator.Strictness.REJECTING_NULL));
				}
				""", "class", c.className, "initArguments", c.initArguments, "initResults", c.initResults, "i", c.i,
				"initDefinitions", c.initDefinitions);
	}

	private static String modifierMessages(BuilderContext c, String stage, String uses) {
		return tpl("""

				@Override
				public ${stage}<${uses}> label(String label) {
					return new ${stage}<>(${initDefinitions}this.d${i}.withMessages(this.d${i}.messages().withLabel(label)));
				}

				@Override
				public ${stage}<${uses}> typeMessage(ViolationMessage message) {
					return new ${stage}<>(${initDefinitions}this.d${i}.withMessages(this.d${i}.messages().withType(message)));
				}
				""", "stage", stage, "uses", uses, "initDefinitions", c.initDefinitions, "i", c.i);
	}

	private static String modifierWithheld(BuilderContext c, String stage) {
		return tpl("""

				@Override
				public ${stage}<${typeUses}> withheld() {
					return new ${stage}<>(${initDefinitions}this.d${i}.asWithheld());
				}
				""", "stage", stage, "typeUses", c.typeUses, "initDefinitions", c.initDefinitions, "i", c.i);
	}

	private static String modifierMap(BuilderContext c, String stage, boolean override) {
		String reverseParam = c.track.reversible ? ", Function<? super X, ? extends R" + c.i + "> reverse" : "";
		String reverseArg = c.track.reversible ? ", reverse" : "";
		if (override) {
			return tpl("""

					@Override
					public <X extends @Nullable Object> ${stage}<${initArguments}A${i}, ${initResults}X> map(Function<? super R${i}, ? extends X> mapper${reverseParam}) {
						return new ${stage}<>(${initDefinitions}this.d${i}.mapped(mapper${reverseArg}));
					}
					""", "stage", stage, "initArguments", c.initArguments, "initResults", c.initResults, "i", c.i,
					"reverseParam", reverseParam, "initDefinitions", c.initDefinitions, "reverseArg", reverseArg);
		}
		String revPhrase = c.track.reversible
				? ", and goes back from the mapped value with the\n\t\t\t\t * other function when the argument is written" : "";
		String revEmail = c.track.reversible ? ", Email::value" : "";
		String revNickname = c.track.reversible ? ", Nickname::value" : "";
		String revExtra = c.track.reversible ? """

				 *
				 * <p>
				 * The reverse returns the value that the function is given, from which the
				 * argument is written as it was before. For every mapped value {@code x},
				 * {@code mapper.apply(reverse.apply(x))} must be equal to {@code x}. A function
				 * without a reverse is not a modifier of this builder: the argument could not be
				 * written back.""" : "";
		String revParamDoc = c.track.reversible
				? "\n\t\t\t\t * @param reverse function that returns the validated value that the mapped value\n\t\t\t\t * is created from"
				: "";
		String revSee = c.track.reversible ? ", Function" : "";
		return tpl("""

				/**
				 * Maps the validated value of the last added argument with the given function,
				 * for example to a value object${revPhrase}:
				 *
				 * <pre>{@code
				 * ._string("email", c -> c.notBlank().email()).map(Email::new${revEmail})
				 * }</pre>
				 *
				 * <p>
				 * The function is applied to a value that satisfies what the argument is added
				 * with, and not to an invalid one. The argument is read, reported and described
				 * as before: only the type of its validated value changes. The modifiers that
				 * decide what {@code null} produces are written after it and apply to the mapped
				 * value, so the function is not given the {@code null} that they accept:
				 * {@code map(Nickname::new${revNickname}).optional()} produces an
				 * {@code Optional<Nickname>}, and a default value is a mapped value. Their
				 * builders do not have this modifier.${revExtra}
				 * @param <X> type of the mapped value
				 * @param mapper function that transforms the validated value${revParamDoc}
				 * @return a builder whose last argument produces the mapped value
				 * @since 0.18.0
				 * @see ValueValidator#map(Function${revSee})
				 */
				public <X extends @Nullable Object> ${stage}<${initArguments}A${i}, ${initResults}X> map(Function<? super R${i}, ? extends X> mapper${reverseParam}) {
					return new ${stage}<>(${initDefinitions}this.d${i}.mapped(mapper${reverseArg}));
				}
				""", "revPhrase", revPhrase, "revEmail", revEmail, "revNickname", revNickname, "revExtra", revExtra,
				"revParamDoc", revParamDoc, "revSee", revSee, "stage", stage, "initArguments", c.initArguments,
				"initResults", c.initResults, "i", c.i, "reverseParam", reverseParam, "initDefinitions",
				c.initDefinitions, "reverseArg", reverseArg);
	}

	private static String modifierRequiredMessage(BuilderContext c, String suffix, String docPhrase) {
		return tpl("""

				/**
				 * Requires ${docPhrase} and reports a
				 * missing value with the given text instead of the message of
				 * {@code object.required}, for a value that only a person can tell how to give,
				 * such as a group of checkboxes that sends no key when no box is checked.
				 *
				 * <pre>{@code
				 * ._list("roles", Yavi._string()).required("Select at least one role")
				 * }</pre>
				 *
				 * <p>
				 * The text is the message: a message formatter that has a message for
				 * {@code object.required} does not replace it (see
				 * {@link ViolationMessage#withText(String)}). The message key
				 * {@code object.required} and the arguments are kept:
				 * <code>{0}</code> is the name or the label of the argument. With
				 * {@code fromMap}, the message is reported for an absent key and for text without
				 * a value. An explicit {@code null} is not missing: it is reported by a
				 * constraint that rejects it, or else with {@code object.notNull}.
				 *
				 * <p>
				 * With {@code apply}, the argument has no absent state and is validated as
				 * before. This is the last modifier of an argument: the returned builder has
				 * none, so one that would accept a missing value cannot follow.
				 * @param messageFormat the text of the message of a missing value
				 * @return a builder whose last argument requires its key
				 * @since 0.18.0
				 */
				public ${class}<${initArguments}A${i}, ${initResults}R${i}> required(String messageFormat) {
					return this.required(ViolationMessage.Default.OBJECT_REQUIRED.withText(messageFormat));
				}

				/**
				 * Requires ${docPhrase} and reports a
				 * missing value with the given message instead of the one of
				 * {@code object.required}. Both the message key and the message format are
				 * replaced, so that a resource bundle can hold the message of this argument.
				 * @param message the message of a missing value
				 * @return a builder whose last argument requires its key
				 * @since 0.18.0
				 * @see #required(String)
				 */
				public ${class}<${initArguments}A${i}, ${initResults}R${i}> required(ViolationMessage message) {
					return new ${class}<>(${initDefinitions}this.d${i}${suffix}.withMessages(this.d${i}.messages().withRequired(message)));
				}
				""", "docPhrase", docPhrase, "class", c.className, "initArguments", c.initArguments, "initResults",
				c.initResults, "i", c.i, "initDefinitions", c.initDefinitions, "suffix", suffix);
	}

	private static String splitByPatternPlain(BuilderContext c) {
		return tpl("""

				/**
				 * Reads the last added list also from text whose elements are separated by the
				 * given pattern, such as one element per line of a {@code textarea}.
				 *
				 * <pre>{@code
				 * ._list("ids", Yavi._integer(c -> c.positive())).splitBy(Pattern.compile("\\\\R"))
				 * }</pre>
				 *
				 * <p>
				 * With {@code fromMap}, the value of the key is read as
				 * {@link ValueValidator#liftList(Pattern)} states: a text is split and so is
				 * every text of a list, so {@code tags=a,b&tags=c} is {@code [a, b, c]}; an
				 * element that was split off is text that stands for a value, so that
				 * {@code 1,2,3} is a list of {@code Integer}; and no element is dropped or
				 * trimmed, except that a separator at the end of the text starts no element.
				 * The violations of an element are located under its index, as those of a
				 * list that is not split are ({@code tags[1]}).
				 *
				 * <p>
				 * With {@code apply}, the argument is a list that holds the elements already
				 * and is validated as before. This is written directly after {@code _list}, or
				 * after its {@code label} and {@code typeMessage}: the returned builder has the
				 * other modifiers of the argument.
				 * @param separator the pattern that separates the elements in a text
				 * @return a builder whose last argument may be given as text
				 * @throws IllegalArgumentException if the pattern matches the empty string
				 * @since 0.18.0
				 */
				public Added<${listTypeUses}> splitBy(Pattern separator) {
					return new Added<>(${initDefinitions}this.d${i}.separatedBy(separator));
				}
				""", "listTypeUses", c.listTypeUses, "initDefinitions", c.initDefinitions, "i", c.i);
	}

	private static String splitByPatternReversible(BuilderContext c) {
		return tpl("""

				/**
				 * Reads the last added list also from text whose elements are separated by the
				 * given pattern, such as one element per line of a {@code textarea}, and writes
				 * it back as text whose elements are joined by the given delimiter.
				 *
				 * <pre>{@code
				 * ._list("urls", Yavi._string(c -> c.url())).splitBy(Pattern.compile("\\\\s*\\\\R\\\\s*"), "\\n")
				 * }</pre>
				 *
				 * <p>
				 * With {@code fromMap}, the value of the key is read as
				 * {@link ValueValidator#liftList(Pattern)} states: a text is split and so is
				 * every text of a list, so {@code tags=a,b&tags=c} is {@code [a, b, c]}; an
				 * element that was split off is text that stands for a value, so that
				 * {@code 1,2,3} is a list of {@code Integer}; and no element is dropped or
				 * trimmed, except that a separator at the end of the text starts no element.
				 * The violations of an element are located under its index, as those of a
				 * list that is not split are ({@code tags[1]}).
				 *
				 * <p>
				 * A validator built with {@code fromMapReversible} writes the list back as the
				 * text of one field, as it does after {@link #splitBy(String)}: the texts of
				 * the elements joined by the delimiter, and {@code null} for an empty list. A
				 * pattern does not tell the text that it separates, so the delimiter is given
				 * with it. A list that is read from one text and written as a list is not what
				 * a field shows, so this builder has no {@code splitBy} of a pattern alone. An
				 * element whose text contains what the pattern matches is not read back as one
				 * element.
				 *
				 * <p>
				 * With {@code apply}, the argument is a list that holds the elements already
				 * and is validated as before. This is written directly after {@code _list}, or
				 * after its {@code label} and {@code typeMessage}: the returned builder has the
				 * other modifiers of the argument.
				 * @param separator the pattern that separates the elements in a text
				 * @param delimiter the text that joins the elements when the list is written,
				 * which the pattern matches as a whole
				 * @return a builder whose last argument may be given as text
				 * @throws IllegalArgumentException if the pattern matches the empty string, or
				 * if it does not match the delimiter, so that the written text would not be
				 * split where it was joined
				 * @since 0.18.0
				 */
				public Added<${listTypeUses}> splitBy(Pattern separator, String delimiter) {
					return new Added<>(${initDefinitions}this.d${i}.separatedBy(separator, delimiter));
				}
				""", "listTypeUses", c.listTypeUses, "initDefinitions", c.initDefinitions, "i", c.i);
	}

	private static String singleCompleteTerminals(BuilderContext c) {
		StringBuilder terminals = new StringBuilder();

		terminals.append("""

				/**
				 * Builds a {@link ObjectInputValidator} that reads every key of the map as the
				 * rest and returns the map of the validated values as the result, as
				 * {@link %s#fromMap()} does for one argument.
				 *
				 * <pre>{@code
				 * ObjectInputValidator<Map<String, Integer>> scores = Yavi.schema()._rest(Yavi._integer()).fromMap();
				 * }</pre>
				 *
				 * <p>
				 * The returned validator also gives the validator of typed arguments of the same
				 * schema with
				 * {@link ObjectInputValidator.WithArgumentsAndRest#toArgumentsValidator()},
				 * which is {@link #get()}.
				 * @return a new object input validator of the map of the validated values, which
				 * also gives the validator of typed arguments
				 * @throws IllegalStateException as {@link #fromMap(Function1)} does
				 */
				public ObjectInputValidator.WithArgumentsAndRest<Arguments1Validator<A1, R1>, R1> fromMap() {
					return ObjectInputValidator.WithArgumentsAndRest.of(this.builder.fromMap(), this.builder.get(),
							(validator, constraints) -> ArgumentsValidators.constrained(validator, constraints));
				}
				""".formatted(c.className));
		if (c.track.reversible) {
			terminals.append("""

					/**
					 * Builds a {@link ObjectInputValidator.Reversible} that reads every key of the
					 * map as the rest and returns the map of the validated values as the result,
					 * which is also what is written back, as {@link %s#fromMapReversible()}
					 * does for one argument.
					 *
					 * <p>
					 * The returned validator also gives the validator of typed arguments of the same
					 * schema with
					 * {@link ObjectInputValidator.Reversible.WithArgumentsAndRest#toArgumentsValidator()},
					 * which is {@link #get()}.
					 * @return a new object input validator of the map of the validated values that
					 * also writes it back and gives the validator of typed arguments
					 * @throws IllegalStateException as {@link #fromMap(Function1)} does
					 */
					public ObjectInputValidator.Reversible.WithArgumentsAndRest<Arguments1Validator<A1, R1>, R1> fromMapReversible() {
						return ObjectInputValidator.Reversible.WithArgumentsAndRest.of(
								this.builder.fromMapReversible(), this.builder.get(),
								(validator, constraints) -> ArgumentsValidators.constrained(validator, constraints));
					}
					""".formatted(c.className));
		}
		return terminals.toString();
	}

	private static String reversibleCompleteTerminals(BuilderContext c) {
		String accessorDocs = joinLines(1, c.i,
				j -> "\t\t\t * @param accessor" + j + " returns the validated value of the argument at position " + j
						+ " from\n\t\t\t * the result");
		String accessorParams = join(1, c.i, j -> "Function<? super X, ? extends R" + j + "> accessor" + j);
		String accessorArgs = join(1, c.i, j -> "accessor" + j);
		String parts = join(1, c.i, j -> "this.builder.d" + j + ".part(" + j + ", accessor" + j + ")");
		String casts = join(1, c.i, j -> "(R" + j + ") values.get(" + (j - 1) + ")");
		StringBuilder terminals = new StringBuilder();
		terminals.append(tpl("""

				/**
				 * Builds a {@link ObjectInputValidator.Reversible} that reads the added arguments
				 * and also writes the result back, as {@link ${class}#fromMapReversible} does.
				 * The rest is written into the same map as the other arguments.
				 *
				 * <p>
				 * The returned validator also gives the validator of typed arguments of the same
				 * schema with
				 * {@link ObjectInputValidator.Reversible.WithArgumentsAndRest#toArgumentsValidator()},
				 * which is what {@link #apply} builds with the same function.
				 * @param <X> type of the result
				 * @param f function that creates the result from the validated values
				${accessorDocs}
				 * @return a new object input validator that also writes the result back and gives
				 * the validator of typed arguments
				 * @throws IllegalStateException as {@link #fromMap} does
				 * @throws IllegalArgumentException as {@link #fromMap} does
				 */
				public <X> ObjectInputValidator.Reversible.WithArgumentsAndRest<Arguments${i}Validator<${aTypes}, X>, X> fromMapReversible(Function${i}<${rSuper}, ? extends X> f, ${accessorParams}) {
					return ObjectInputValidator.Reversible.WithArgumentsAndRest.of(
							ObjectInputValidator.ofReversible(List.of(${parts}), values -> f.apply(${casts})),
							this.builder.apply(f),
							(validator, constraints) -> ArgumentsValidators.constrained(validator, constraints));
				}

				/**
				 * Builds a {@link ObjectInputValidator.Reversible} like
				 * {@link #fromMapReversible} that creates the result with the given function
				 * that can fail, as {@link ${class}#flatFromMapReversible} does.
				 *
				 * <p>
				 * The returned validator also gives the validator of typed arguments of the same
				 * schema with
				 * {@link ObjectInputValidator.Reversible.WithArgumentsAndRest#toArgumentsValidator()},
				 * which is what {@link #flatApply} builds with the same function.
				 * @param <X> type of the result
				 * @param f function that creates the result from the validated values or reports
				 * violations
				${accessorDocs}
				 * @return a new object input validator that also writes the result back and gives
				 * the validator of typed arguments
				 * @throws IllegalStateException as {@link #fromMap} does
				 * @throws IllegalArgumentException as {@link #fromMap} does
				 */
				public <X> ObjectInputValidator.Reversible.WithArgumentsAndRest<Arguments${i}Validator<${aTypes}, X>, X> flatFromMapReversible(Function${i}<${rSuper}, ? extends Validated<? extends X>> f, ${accessorParams}) {
					return ObjectInputValidator.Reversible.WithArgumentsAndRest.of(
							ObjectInputValidator.flatOfReversible(List.of(${parts}), values -> f.apply(${casts})),
							this.builder.flatApply(f),
							(validator, constraints) -> ArgumentsValidators.constrained(validator, constraints));
				}
				""", "class", c.className, "accessorDocs", accessorDocs, "i", c.i, "rSuper", c.rSuper,
				"accessorParams", accessorParams, "aTypes", c.aTypes, "parts", parts, "casts", casts));
		return terminals.toString();
	}

	private static String join(int from, int to, IntFunction<String> mapper) {
		return IntStream.rangeClosed(from, to).mapToObj(mapper).collect(Collectors.joining(", "));
	}

	private static String joinLines(int from, int to, IntFunction<String> mapper) {
		return IntStream.rangeClosed(from, to).mapToObj(mapper).collect(Collectors.joining("\n"));
	}

	private static String concat(int from, int to, IntFunction<String> mapper) {
		return IntStream.rangeClosed(from, to).mapToObj(mapper).collect(Collectors.joining());
	}

	private static String tpl(String template, Object... keysAndValues) {
		String result = template;
		for (int i = 0; i < keysAndValues.length; i += 2) {
			result = result.replace("${" + keysAndValues[i] + "}", String.valueOf(keysAndValues[i + 1]));
		}
		if (result.contains("${")) {
			int start = result.indexOf("${");
			throw new IllegalStateException("Unresolved placeholder: " + result.substring(start, Math.min(result.length(), start + 40)));
		}
		return result;
	}

	private static void write(String relativePath, String content) throws IOException {
		Path file = SOURCE_ROOT.resolve(relativePath);
		Files.createDirectories(file.getParent());
		Files.writeString(file, content);
		System.out.println(file);
	}

}

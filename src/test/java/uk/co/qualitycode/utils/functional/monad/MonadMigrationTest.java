package uk.co.qualitycode.utils.functional.monad;

import io.vavr.collection.HashMap;
import io.vavr.collection.Map;
import io.vavr.control.Try;
import org.junit.jupiter.api.Test;

import java.util.function.BinaryOperator;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * How to move a computation from one monad to another.
 * <p>
 * {@code flatMap} cannot do it on its own. Its function must return the <em>same</em> kind of monad as the receiver,
 * so {@code option.flatMap(parse)}, where {@code parse} returns an Either, does not compile: the witnesses differ.
 * Migration is a separate, explicit step, a <em>natural transformation</em> from one monad to the other, after which
 * {@code flatMap} carries on in the target monad. {@link #flatMapInto} packages the two steps.
 * <p>
 * The scenario reads a port number from configuration and migrates as it learns more about what can go wrong:
 * <ol>
 *     <li>{@link Option}: is the key present? There is no room to say why not.</li>
 *     <li>{@link Either}: parsing can fail, and the failure needs a reason.</li>
 *     <li>{@link IOrM}: a privileged port is usable but deserves a warning, so a result can carry both.</li>
 * </ol>
 */
class MonadMigrationTest {
    private static final BinaryOperator<java.lang.String> JOIN_WARNINGS = (earlier, later) -> earlier + "; " + later;

    private static final Map<java.lang.String, java.lang.String> CONFIG = HashMap.of(
            "port", "8080",
            "admin-port", "80",
            "bad-port", "eighty");

    /**
     * A natural transformation: moves any monad {@code F} to monad {@code G} without touching the values. It is a
     * generic method, so it cannot be a lambda, but a method reference can implement it, as with {@link AnyM.Pure}.
     */
    @FunctionalInterface
    private interface Migration<F, G> {
        <T> AnyM<G, T> apply(AnyM<F, T> source);
    }

    /**
     * A {@code flatMap} that migrates: convert first, then bind in the target monad.
     */
    private static <F, G, T, U> AnyM<G, U> flatMapInto(final AnyM<F, T> source,
                                                       final Migration<F, G> migration,
                                                       final Function<? super T, ? extends AnyM<G, U>> f) {
        return migration.apply(source).flatMap(f);
    }

    private static <T> AnyM<Either.Witness<java.lang.String>, T> optionToEither(final AnyM<Option.Witness, T> option) {
        return Either.fromOption(Option.narrow(option), "missing");
    }

    private static <T> AnyM<IOrM.Witness<java.lang.String>, T> eitherToIOr(final AnyM<Either.Witness<java.lang.String>, T> either) {
        return Either.narrow(either).<AnyM<IOrM.Witness<java.lang.String>, T>>fold(
                reason -> IOrM.left(JOIN_WARNINGS, reason),
                value -> IOrM.right(JOIN_WARNINGS, value));
    }

    private static final Migration<Option.Witness, Either.Witness<java.lang.String>> OPTION_TO_EITHER =
            MonadMigrationTest::optionToEither;

    private static final Migration<Either.Witness<java.lang.String>, IOrM.Witness<java.lang.String>> EITHER_TO_IOR =
            MonadMigrationTest::eitherToIOr;

    private static Either<java.lang.String, Integer> parse(final java.lang.String text) {
        return Try.of(() -> Integer.valueOf(text))
                .map(Either::<java.lang.String, Integer>right)
                .getOrElse(() -> Either.left("not a number: " + text));
    }

    private static IOrM<java.lang.String, Integer> warnIfPrivileged(final int port) {
        return port < 1024
                ? IOrM.both(JOIN_WARNINGS, "privileged port " + port, port)
                : IOrM.right(JOIN_WARNINGS, port);
    }

    private static Option<java.lang.String> lookup(final java.lang.String key) {
        return Option.of(CONFIG.get(key));
    }

    private static Either<java.lang.String, Integer> parsedPort(final java.lang.String key) {
        return Either.narrow(flatMapInto(lookup(key), OPTION_TO_EITHER, MonadMigrationTest::parse));
    }

    private static IOrM<java.lang.String, Integer> checkedPort(final java.lang.String key) {
        return IOrM.narrow(flatMapInto(parsedPort(key), EITHER_TO_IOR, MonadMigrationTest::warnIfPrivileged));
    }

    @Test
    void optionMigratesToEitherSoThatAbsenceGetsAReason() {
        assertThat(Either.narrow(OPTION_TO_EITHER.apply(Option.of(8080)))).isEqualTo(Either.right(8080));
        assertThat(Either.narrow(OPTION_TO_EITHER.apply(Option.<Integer>none()))).isEqualTo(Either.left("missing"));
    }

    @Test
    void migratingAnOptionThenBindingInEitherExplainsEachKindOfFailure() {
        assertThat(parsedPort("port")).isEqualTo(Either.right(8080));
        assertThat(parsedPort("absent-port")).isEqualTo(Either.left("missing"));
        assertThat(parsedPort("bad-port")).isEqualTo(Either.left("not a number: eighty"));
    }

    @Test
    void eitherMigratesToIOrMSoThatSuccessCanCarryAWarning() {
        assertThat(checkedPort("port")).isEqualTo(IOrM.right(JOIN_WARNINGS, 8080));
        assertThat(checkedPort("admin-port")).isEqualTo(IOrM.both(JOIN_WARNINGS, "privileged port 80", 80));
    }

    @Test
    void aFailureBeforeTheMigrationStaysAFailureAfterIt() {
        assertThat(checkedPort("absent-port")).isEqualTo(IOrM.left(JOIN_WARNINGS, "missing"));
        assertThat(checkedPort("bad-port")).isEqualTo(IOrM.left(JOIN_WARNINGS, "not a number: eighty"));
    }

    @Test
    void bindingContinuesInTheTargetMonadAfterMigrating() {
        final IOrM<java.lang.String, Integer> result = IOrM.narrow(flatMapInto(
                parsedPort("admin-port"), EITHER_TO_IOR,
                port -> warnIfPrivileged(port).flatMap(p -> IOrM.both(JOIN_WARNINGS, "will bind to all interfaces", p))));

        assertThat(result).isEqualTo(IOrM.both(JOIN_WARNINGS, "privileged port 80; will bind to all interfaces", 80));
    }

    @Test
    void migrationKeepsTheShapeSoConvertingBackRecoversTheOriginal() {
        final Option<Integer> some = Option.of(8080);
        final Option<Integer> none = Option.none();

        assertThat(Either.narrow(OPTION_TO_EITHER.apply(some)).toOption()).isEqualTo(some);
        assertThat(Either.narrow(OPTION_TO_EITHER.apply(none)).toOption()).isEqualTo(none);
    }

    @Test
    void migratingThenBindingEqualsBindingThenMigratingWhenTheFunctionIsPure() {
        final Option<java.lang.String> some = lookup("port");

        final Either<java.lang.String, Integer> migratedFirst = Either.narrow(OPTION_TO_EITHER.apply(some)).flatMap(text -> Either.right(text.length()));
        final Either<java.lang.String, Integer> boundFirst = Either.narrow(OPTION_TO_EITHER.apply(some.map(java.lang.String::length)));

        assertThat(migratedFirst).isEqualTo(boundFirst);
    }
}

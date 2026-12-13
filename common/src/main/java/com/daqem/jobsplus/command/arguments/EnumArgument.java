package com.daqem.jobsplus.command.arguments;

import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.player.job.powerup.PowerupState;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.codec.ByteBufCodecs;

import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class EnumArgument<T extends Enum<T>> implements SerializableArgument.ContextFree<T> {

    public static final SerializableArgument.Type<EnumArgument<?>> TYPE = new SerializableArgument.Type<>(
            Codec.STRING.<EnumArgument<?>>xmap(EnumArgument::byClassName, EnumArgument::className).fieldOf("enum"),
            ByteBufCodecs.STRING_UTF8.<EnumArgument<?>>map(EnumArgument::byClassName, EnumArgument::className)
    );
    private static final Dynamic2CommandExceptionType INVALID_ENUM = new Dynamic2CommandExceptionType(
            (found, constants) -> JobsPlus.API.translatable("command.arguments.enum.invalid", constants, found));
    private final Class<T> enumClass;

    public static <R extends Enum<R>> ArgumentType<R> enumArgument(Class<R> enumClass) {
        return new EnumArgument<>(enumClass).toBrigadier();
    }

    private EnumArgument(final Class<T> enumClass) {
        this.enumClass = enumClass;
    }

    @Override
    public T parse(final StringReader reader) throws CommandSyntaxException {
        String name = reader.readUnquotedString();
        try {
            return Enum.valueOf(enumClass, name);
        } catch (IllegalArgumentException e) {
            throw INVALID_ENUM.createWithContext(reader, name, Arrays.toString(Arrays.stream(enumClass.getEnumConstants()).map(Enum::name).toArray()));
        }
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
        return SuggestionContext.suggest(Stream.of(enumClass.getEnumConstants()).map(Enum::name), builder);
    }

    @Override
    public Collection<String> getExamples() {
        return Stream.of(enumClass.getEnumConstants()).map(Enum::name).collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    @Override
    public SerializableArgument.Type<EnumArgument<T>> type() {
        return (SerializableArgument.Type<EnumArgument<T>>) (SerializableArgument.Type<?>) TYPE;
    }

    private String className() {
        return enumClass.getName();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static EnumArgument<?> byClassName(String name) {
        try {
            Class<?> clazz = Class.forName(name);
            if (clazz.isEnum()) {
                return new EnumArgument(clazz);
            }
        } catch (ClassNotFoundException ignored) {
        }
        // Fallback to a safe default enum to prevent a crash on unknown enum classes.
        return new EnumArgument<>(PowerupState.class);
    }
}

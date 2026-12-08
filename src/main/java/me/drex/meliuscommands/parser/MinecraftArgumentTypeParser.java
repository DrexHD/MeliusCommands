/*
 * This file is part of commodore, licensed under the MIT License.
 *
 *  Copyright (c) lucko (Luck) <luck@lucko.me>
 *  Copyright (c) contributors
 *
 *  Permission is hereby granted, free of charge, to any person obtaining a copy
 *  of this software and associated documentation files (the "Software"), to deal
 *  in the Software without restriction, including without limitation the rights
 *  to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *  copies of the Software, and to permit persons to whom the Software is
 *  furnished to do so, subject to the following conditions:
 *
 *  The above copyright notice and this permission notice shall be included in all
 *  copies or substantial portions of the Software.
 *
 *  THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *  IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 *  FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 *  AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 *  LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *  OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 *  SOFTWARE.
 */

package me.drex.meliuscommands.parser;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.serialization.JsonOps;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.commands.arguments.ResourceSelectorArgument;
import net.minecraft.commands.arguments.ScoreHolderArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.commands.arguments.coordinates.Vec2Argument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.Map;

public class MinecraftArgumentTypeParser implements ArgumentTypeParser {

    public static final MinecraftArgumentTypeParser INSTANCE = new MinecraftArgumentTypeParser();
    private static final Map<Identifier, ArgumentParserFunction> ARGUMENT_TYPE_PARSERS = Map.of(
        Identifier.withDefaultNamespace("entity"), MinecraftArgumentTypeParser::parseEntityArgumentType,
        Identifier.withDefaultNamespace("resource"), (args) -> ResourceArgument.resource(ResourceKey.createRegistryKey(Identifier.parse(args))),
        Identifier.withDefaultNamespace("resource_or_tag"), (args) -> ResourceOrTagArgument.resourceOrTag(ResourceKey.createRegistryKey(Identifier.parse(args))),
        Identifier.withDefaultNamespace("resource_selector"), ( args) -> ResourceSelectorArgument.resourceSelector(ResourceKey.createRegistryKey(Identifier.parse(args))),
        Identifier.withDefaultNamespace("score_holder"), (args) -> Boolean.parseBoolean(args) ? ScoreHolderArgument.scoreHolders() : ScoreHolderArgument.scoreHolder(),
        Identifier.withDefaultNamespace("time"), (args) -> TimeArgument.time(Integer.parseInt(args)),
        Identifier.withDefaultNamespace("vec2"), (args) -> Vec2Argument.vec2(Boolean.parseBoolean(args)),
        Identifier.withDefaultNamespace("vec3"), (args) -> Vec3Argument.vec3(Boolean.parseBoolean(args))
    );

    private MinecraftArgumentTypeParser() {
    }

    @Override
    public boolean canParse(Identifier resourceLocation) {
        return BuiltInRegistries.COMMAND_ARGUMENT_TYPE.containsKey(resourceLocation);
    }

    @Override
    public ArgumentType<?> parse(Identifier resourceLocation, String args) {
        ArgumentParserFunction parserFunction = ARGUMENT_TYPE_PARSERS.get(resourceLocation);
        if (parserFunction != null) {
            return parserFunction.parse(args);
        }
        SerializableArgument.Type<?> type = BuiltInRegistries.COMMAND_ARGUMENT_TYPE.getValue(resourceLocation);
        if (type == null) {
            throw new IllegalArgumentException(resourceLocation.toString());
        }
        SerializableArgument<?> argument = type.codec().codec().parse(JsonOps.INSTANCE, new JsonObject())
            .getOrThrow(error -> new RuntimeException("Failed to construct argument type " + resourceLocation + ": " + error));
        return argument.toBrigadier();
    }

    private static ArgumentType<?> parseEntityArgumentType(String args) {
        return switch (args) {
            case "entity" -> EntityArgument.entity();
            case "entities" -> EntityArgument.entities();
            case "player" -> EntityArgument.player();
            case "players" -> EntityArgument.players();
            default ->
                throw new IllegalArgumentException("Unknown entity selection type: \"" + args + "\". Use entity, entities, player or players.");
        };
    }

    @FunctionalInterface
    interface ArgumentParserFunction {
        ArgumentType<?> parse(String args);
    }

}
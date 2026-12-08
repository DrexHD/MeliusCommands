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

import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.LongArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.resources.Identifier;

import java.util.Arrays;

public class BrigadierArgumentTypeParser implements ArgumentTypeParser {
    public static final BrigadierArgumentTypeParser INSTANCE = new BrigadierArgumentTypeParser();

    private BrigadierArgumentTypeParser() {

    }

    @Override
    public boolean canParse(Identifier resourceLocation) {
        if (!resourceLocation.getNamespace().equals("brigadier")) {
            return false;
        }

        return switch (resourceLocation.getPath()) {
            case "bool", "string", "integer", "long", "float", "double" -> true;
            default -> false;
        };
    }

    @Override
    public ArgumentType<?> parse(Identifier resourceLocation, String args) {
        return switch (resourceLocation.getPath()) {
            case "bool" -> BooleanArgument.bool();
            case "string" -> parseStringArgumentType(args);
            case "integer" -> parseIntegerArgumentType(args);
            case "double" -> parseDoubleArgumentType(args);
            case "long" -> parseLongArgumentType(args);
            case "float" -> parseFloatArgumentType(args);
            default -> throw new AssertionError();
        };
    }

    private static ArgumentType<String> parseStringArgumentType(String args) {

        return switch (args) {
            case "word", "single_word" -> StringArgument.word();
            case "phrase", "quotable_phrase" -> StringArgument.string();
            case "greedy", "greedy_phrase" -> StringArgument.greedyString();
            default -> throw new IllegalArgumentException("Unknown string type: " + args);
        };
    }

    private static ArgumentType<Integer> parseIntegerArgumentType(String args) {
        String[] arguments = splitArguments(args);
        if (arguments.length > 2) {
            throw new IllegalArgumentException("Expected 0-2 arguments, but received " + arguments.length + ": " + Arrays.toString(arguments));
        } else {
            if (arguments.length > 0) {
                int min = Integer.parseInt(arguments[0]);
                if (arguments.length > 1) {
                    int max = Integer.parseInt(arguments[1]);
                    return IntegerArgument.integer(min, max);
                }
                return IntegerArgument.integer(min);
            }
            return IntegerArgument.integer();
        }
    }

    private static ArgumentType<Double> parseDoubleArgumentType(String args) {
        String[] arguments = splitArguments(args);
        if (arguments.length > 2) {
            throw new IllegalArgumentException("Expected 0-2 arguments, but received " + arguments.length + ": " + Arrays.toString(arguments));
        } else {
            if (arguments.length > 0) {
                double min = Double.parseDouble(arguments[0]);
                if (arguments.length > 1) {
                    double max = Double.parseDouble(arguments[1]);
                    return DoubleArgument.doubleArg(min, max);
                }
                return DoubleArgument.doubleArg(min);
            }
            return DoubleArgument.doubleArg();
        }
    }

    private static ArgumentType<Long> parseLongArgumentType(String args) {
        String[] arguments = splitArguments(args);
        if (arguments.length > 2) {
            throw new IllegalArgumentException("Expected 0-2 arguments, but received " + arguments.length + ": " + Arrays.toString(arguments));
        } else {
            if (arguments.length > 0) {
                long min = Long.parseLong(arguments[0]);
                if (arguments.length > 1) {
                    long max = Long.parseLong(arguments[1]);
                    return LongArgument.longArg(min, max);
                }
                return LongArgument.longArg(min);
            }
            return LongArgument.longArg();
        }
    }

    private static ArgumentType<Float> parseFloatArgumentType(String args) {
        String[] arguments = splitArguments(args);
        if (arguments.length > 2) {
            throw new IllegalArgumentException("Expected 0-2 arguments, but received " + arguments.length + ": " + Arrays.toString(arguments));
        } else {
            if (arguments.length > 0) {
                float min = Float.parseFloat(arguments[0]);
                if (arguments.length > 1) {
                    float max = Float.parseFloat(arguments[1]);
                    return FloatArgument.floatArg(min, max);
                }
                return FloatArgument.floatArg(min);
            }
            return FloatArgument.floatArg();
        }
    }
    
    private static String[] splitArguments(String args) {
        if (args.isEmpty()) {
            return new String[0];
        }
        return args.split(" ");
    }

}

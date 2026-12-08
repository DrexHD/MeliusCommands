package me.drex.meliuscommands.util;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;

import java.util.HashMap;
import java.util.Map;

public class PathCache {

    private static final Map<CommandNode, String> PATH_CACHE = new HashMap<>();

    public static String getPath(CommandDispatcher dispatcher, CommandNode node) {
        return PATH_CACHE.computeIfAbsent(node, ignored -> String.join(".", dispatcher.getPath(node)));
    }

    public static void invalidate() {
        PATH_CACHE.clear();
    }

}

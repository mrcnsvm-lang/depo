package com.benimmodum.hile;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class HileModuClient implements ClientModInitializer {
    private static boolean nightVisionEnabled = false;
    private static boolean xrayEnabled = false;

    private static KeyBinding nightVisionKey;
    private static KeyBinding xrayKey;
    private static KeyBinding cloneItemKey;
    private static KeyBinding loadFromFolderKey;
    private static KeyBinding searchGuiKey;

    // Popüler eşyaların Türkçe karşılıkları (kayıtlı çevirilerle birleşir)
    private static final Map<String, Item> TURKCE_ESYALAR = new LinkedHashMap<>();

    static {
        TURKCE_ESYALAR.put("spawner", Items.SPAWNER);
        TURKCE_ESYALAR.put("spavner", Items.SPAWNER);
        TURKCE_ESYALAR.put("inek yumurtası", Items.COW_SPAWN_EGG);
        TURKCE_ESYALAR.put("inek", Items.COW_SPAWN_EGG);
        TURKCE_ESYALAR.put("aksolot kovası", Items.AXOLOTL_BUCKET);
        TURKCE_ESYALAR.put("aksolot", Items.AXOLOTL_BUCKET);
        TURKCE_ESYALAR.put("elmas kılıç", Items.DIAMOND_SWORD);
        TURKCE_ESYALAR.put("elmas kazma", Items.DIAMOND_PICKAXE);
        TURKCE_ESYALAR.put("elmas balta", Items.DIAMOND_AXE);
        TURKCE_ESYALAR.put("elmas kürek", Items.DIAMOND_SHOVEL);
        TURKCE_ESYALAR.put("elmas", Items.DIAMOND);
        TURKCE_ESYALAR.put("netherit külçesi", Items.NETHERITE_INGOT);
        TURKCE_ESYALAR.put("netherit hurdası", Items.NETHERITE_SCRAP);
        TURKCE_ESYALAR.put("netherit kılıç", Items.NETHERITE_SWORD);
        TURKCE_ESYALAR.put("netherit kazma", Items.NETHERITE_PICKAXE);
        TURKCE_ESYALAR.put("altın elma", Items.GOLDEN_APPLE);
        TURKCE_ESYALAR.put("büyülü altın elma", Items.ENCHANTED_GOLDEN_APPLE);
        TURKCE_ESYALAR.put("altın külçesi", Items.GOLD_INGOT);
        TURKCE_ESYALAR.put("zümrüt", Items.EMERALD);
        TURKCE_ESYALAR.put("ölümsüzlük totemi", Items.TOTEM_OF_UNDYING);
        TURKCE_ESYALAR.put("elitra", Items.ELYTRA);
        TURKCE_ESYALAR.put("ender incisi", Items.ENDER_PEARL);
        TURKCE_ESYALAR.put("ender gözü", Items.ENDER_EYE);
        TURKCE_ESYALAR.put("yay", Items.BOW);
        TURKCE_ESYALAR.put("ok", Items.ARROW);
        TURKCE_ESYALAR.put("kalkan", Items.SHIELD);
        TURKCE_ESYALAR.put("meşale", Items.TORCH);
        TURKCE_ESYALAR.put("roket havai fişek", Items.FIREWORK_ROCKET);
        TURKCE_ESYALAR.put("süt kovası", Items.MILK_BUCKET);
        TURKCE_ESYALAR.put("su kovası", Items.WATER_BUCKET);
        TURKCE_ESYALAR.put("lav kovası", Items.LAVA_BUCKET);
        TURKCE_ESYALAR.put("simya masası", Items.BREWING_STAND);
        TURKCE_ESYALAR.put("örs", Items.ANVIL);
        TURKCE_ESYALAR.put("büyü masası", Items.ENCHANTING_TABLE);
        TURKCE_ESYALAR.put("sandık", Items.CHEST);
        TURKCE_ESYALAR.put("ender sandığı", Items.ENDER_CHEST);
    }

    @Override
    public void onInitializeClient() {
        nightVisionKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hilemodu.nightvision",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.hilemodu.main"
        ));

        xrayKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hilemodu.xray",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_X,
                "category.hilemodu.main"
        ));

        cloneItemKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hilemodu.clone",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "category.hilemodu.main"
        ));

        loadFromFolderKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hilemodu.loadfolder",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                "category.hilemodu.main"
        ));

        searchGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hilemodu.searchgui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                "category.hilemodu.main"
        ));

        ensureItemListFileExists();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (nightVisionKey.wasPressed()) {
                nightVisionEnabled = !nightVisionEnabled;
                client.player.sendMessage(
                        Text.literal("§e[HileModu] §fGece Görüşü: " + (nightVisionEnabled ? "§aAÇIK" : "§cKAPALI")),
                        true
                );
            }

            while (xrayKey.wasPressed()) {
                xrayEnabled = !xrayEnabled;
                client.player.sendMessage(
                        Text.literal("§e[HileModu] §fX-Ray: " + (xrayEnabled ? "§aAÇIK" : "§cKAPALI")),
                        true
                );
                if (xrayEnabled && client.world != null) {
                    int oresFound = countNearbyOres(client.player.getBlockPos(), client);
                    client.player.sendMessage(
                            Text.literal("§b[X-Ray] §fYakında §a" + oresFound + " §fdeğerli maden bloğu tarandı."),
                            false
                    );
                }
            }

            while (cloneItemKey.wasPressed()) {
                ItemStack heldStack = client.player.getMainHandStack();
                if (heldStack.isEmpty()) {
                    client.player.sendMessage(Text.literal("§c[HileModu] §fElinde klonlanacak bir eşya tutmalısın."), true);
                } else {
                    ItemStack copy = heldStack.copy();
                    boolean added = client.player.getInventory().insertStack(copy);
                    client.player.sendMessage(
                            Text.literal(added
                                    ? "§a[HileModu] §fEşya klonlandı: " + copy.getName().getString()
                                    : "§c[HileModu] §fEnvanter dolu, klonlanamadı."),
                            true
                    );
                }
            }

            while (loadFromFolderKey.wasPressed()) {
                giveItemsFromFolderFile(client);
            }

            while (searchGuiKey.wasPressed()) {
                client.setScreen(new EsyaAramaScreen(Text.literal("Türkçe Eşya Arama")));
            }

            if (nightVisionEnabled && client.options != null) {
                if (client.options.getGamma().getValue() < 15.0) {
                    client.options.getGamma().setValue(15.0);
                }
            }
        });
    }

    public static Map<String, Item> getAllTurkishItems() {
        Map<String, Item> combined = new LinkedHashMap<>(TURKCE_ESYALAR);

        for (Item item : Registries.ITEM) {
            if (item == Items.AIR) continue;
            String trName = item.getName().getString().toLowerCase(new Locale("tr", "TR"));
            if (!trName.isBlank() && !combined.containsKey(trName)) {
                combined.put(trName, item);
            }
        }
        return combined;
    }

    public static void giveAndSaveItem(MinecraftClient client, String turkishName, Item item) {
        if (client.player == null) return;
        ItemStack stack = new ItemStack(item, 1);
        boolean added = client.player.getInventory().insertStack(stack);

        Identifier id = Registries.ITEM.getId(item);
        appendItemToFolderFile(id.toString());

        client.player.sendMessage(
                Text.literal((added ? "§a[Alındı] §f" : "§c[Envanter Dolu] §f")
                        + capitalize(turkishName) + " §7(" + id + ") §a-> klasöre kaydedildi."),
                false
        );
    }

    private static String capitalize(String text) {
        if (text == null || text.isEmpty()) return text;
        return text.substring(0, 1).toUpperCase(new Locale("tr", "TR")) + text.substring(1);
    }

    private static Path getItemListPath() {
        return Paths.get(System.getenv("APPDATA") != null ? System.getenv("APPDATA") : ".", ".minecraft", "hile_esyalari", "esya_listesi.txt");
    }

    private static void ensureItemListFileExists() {
        try {
            Path path = getItemListPath();
            if (Files.notExists(path.getParent())) {
                Files.createDirectories(path.getParent());
            }
            if (Files.notExists(path)) {
                List<String> defaults = List.of(
                        "minecraft:diamond_sword",
                        "minecraft:elytra",
                        "minecraft:golden_apple"
                );
                Files.write(path, defaults, StandardCharsets.UTF_8);
            }
        } catch (IOException ignored) {
        }
    }

    private static void appendItemToFolderFile(String itemId) {
        try {
            ensureItemListFileExists();
            Path path = getItemListPath();
            List<String> existing = Files.readAllLines(path, StandardCharsets.UTF_8);
            if (!existing.contains(itemId)) {
                Files.write(
                        path,
                        List.of(itemId),
                        StandardCharsets.UTF_8,
                        StandardOpenOption.APPEND
                );
            }
        } catch (IOException ignored) {
        }
    }

    private static void giveItemsFromFolderFile(MinecraftClient client) {
        if (client.player == null) return;
        Path path = getItemListPath();
        ensureItemListFileExists();

        try {
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            int givenCount = 0;

            for (String rawLine : lines) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                Identifier id = Identifier.tryParse(line);
                if (id != null && Registries.ITEM.containsId(id)) {
                    Item item = Registries.ITEM.get(id);
                    ItemStack stack = new ItemStack(item, Math.min(item.getMaxCount(), 1));
                    if (client.player.getInventory().insertStack(stack)) {
                        givenCount++;
                    }
                }
            }

            client.player.sendMessage(
                    Text.literal("§a[Klasör] §f" + givenCount + " eşya §e" + path.getParent().toString() + " §fklasöründen alındı."),
                    false
            );
        } catch (IOException e) {
            client.player.sendMessage(
                    Text.literal("§c[Klasör] §fEşya listesi okunamadı: " + path.toString()),
                    false
            );
        }
    }

    private static int countNearbyOres(BlockPos center, MinecraftClient client) {
        if (client.world == null) return 0;
        int count = 0;
        int radius = 16;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockPos pos = center.add(dx, dy, dz);
                    Block block = client.world.getBlockState(pos).getBlock();
                    if (isTargetOre(block)) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    private static boolean isTargetOre(Block block) {
        return block == Blocks.DIAMOND_ORE
                || block == Blocks.DEEPSLATE_DIAMOND_ORE
                || block == Blocks.EMERALD_ORE
                || block == Blocks.DEEPSLATE_EMERALD_ORE
                || block == Blocks.GOLD_ORE
                || block == Blocks.DEEPSLATE_GOLD_ORE
                || block == Blocks.ANCIENT_DEBRIS;
    }

    public static class EsyaAramaScreen extends Screen {
        private TextFieldWidget searchField;
        private List> filteredItems;
        private final Map<String, Item> allItems;

        protected EsyaAramaScreen(Text title) {
            super(title);
            this.allItems = getAllTurkishItems();
            this.filteredItems = allItems.entrySet().stream().limit(8).collect(Collectors.toList());
        }

        @Override
        protected void init() {
            int centerX = this.width / 2;

            searchField = new TextFieldWidget(
                    this.textRenderer,
                    centerX - 110,
                    35,
                    220,
                    20,
                    Text.literal("Türkçe eşya adı yaz...")
            );
            searchField.setChangedListener(this::updateResults);
            this.addSelectableChild(searchField);
            this.setInitialFocus(searchField);

            rebuildButtons();
        }

        private void updateResults(String query) {
            String q = query.toLowerCase(new Locale("tr", "TR")).trim();
            if (q.isEmpty()) {
                filteredItems = allItems.entrySet().stream().limit(8).collect(Collectors.toList());
            } else {
                filteredItems = allItems.entrySet().stream()
                        .filter(entry -> entry.getKey().contains(q)
                                || Registries.ITEM.getId(entry.getValue()).toString().contains(q))
                        .limit(8)
                        .collect(Collectors.toList());
            }
            rebuildButtons();
        }

        private void rebuildButtons() {
            this.clearChildren();
            if (searchField != null) {
                this.addDrawableChild(searchField);
            }

            int centerX = this.width / 2;
            int startY = 65;

            for (int i = 0; i < filteredItems.size(); i++) {
                Map.Entry<String, Item> entry = filteredItems.get(i);
                String label = capitalize(entry.getKey()) + " -> Al ve Kaydet";
                int y = startY + (i * 24);

                this.addDrawableChild(ButtonWidget.builder(Text.literal(label), button -> {
                    if (this.client != null) {
                        giveAndSaveItem(this.client, entry.getKey(), entry.getValue());
                    }
                }).dimensions(centerX - 110, y, 220, 20).build());
            }
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            this.renderBackground(context, mouseX, mouseY, delta);
            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    "Türkçe Eşya Arama (Klasöre Kaydeder ve Verir)",
                    this.width / 2,
                    16,
                    0xFFFFFF
            );
            super.render(context, mouseX, mouseY, delta);
            if (searchField != null) {
                searchField.render(context, mouseX, mouseY, delta);
            }
        }
    }
}
package com.CustomUI.ui;

import com.lowdragmc.lowdraglib2.gui.factory.PlayerUIMenuType;
import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.SupplierDataSource;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.elements.*;
import com.lowdragmc.lowdraglib2.gui.ui.styletemplate.Sprites;
import dev.vfyjxf.taffy.style.FlexDirection;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.util.concurrent.atomic.AtomicInteger;

public class ControlPanelUI implements PlayerUIMenuType.PlayerUIHolder {

    @Override
    public ModularUI createUI(Player player) {
        var value = new AtomicInteger(0);

        var root = new UIElement();
        root.layout(layout -> {
            layout.flexDirection(FlexDirection.COLUMN);
            layout.paddingAll(8);
            layout.gapAll(6);
            layout.width(180);
        });
        root.style(style -> style.backgroundTexture(Sprites.BORDER));

        var title = new Label()
                .setText("Мой первый UI")
                .textStyle(s -> s
                        .fontSize(16)
                        .textAlignHorizontal(Horizontal.CENTER));
        title.layout(layout -> layout.height(18));

        var counterLabel = new Label()
                .bindDataSource(SupplierDataSource.of(() ->
                        Component.literal("Счётчик: " + value.get())));
        counterLabel.layout(layout -> layout.height(12));

        var btnRow = new UIElement();
        btnRow.layout(layout -> {
            layout.flexDirection(FlexDirection.ROW);
            layout.gapAll(4);
            layout.height(16);
        });

        var minusBtn = new Button().setText("-")
                .setOnClick(e -> {
                    if (value.get() > 0) value.decrementAndGet();
                });
        minusBtn.layout(layout -> layout.flex(1));

        var plusBtn = new Button().setText("+")
                .setOnClick(e -> {
                    if (value.get() < 100) value.incrementAndGet();
                });
        plusBtn.layout(layout -> layout.flex(1));

        var resetBtn = new Button().setText("Сброс")
                .setOnClick(e -> value.set(0));
        resetBtn.layout(layout -> layout.flex(2));

        btnRow.addChildren(minusBtn, plusBtn, resetBtn);

        var slider = new ProgressBar()
                .bindDataSource(SupplierDataSource.of(() -> value.get() / 100f))
                .label(label -> label.bindDataSource(SupplierDataSource.of(() ->
                        Component.literal(value.get() + "%"))));
        slider.layout(layout -> layout.height(16));

        root.addChildren(title, counterLabel, btnRow, slider);

        return new ModularUI(UI.of(root));
    }

    @Override
    public boolean isStillValid(Player player) {
        return true;
    }
}

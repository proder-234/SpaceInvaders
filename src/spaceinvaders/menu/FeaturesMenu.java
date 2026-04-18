package spaceinvaders.menu;

import spaceinvaders.core.GameState;
import spaceinvaders.entities.PowerUp;

import javax.swing.*;

/**
 * Optional gameplay features. Previously this menu also hosted the
 * Endless-Waves / Enemy-Fire / Lives toggles, but those have moved to the
 * title-screen mode picker — selecting CLASSIC vs CLUSTERS flips them
 * together as a single coherent preset. This menu is hidden altogether in
 * CLASSIC mode (the original project had no such features).
 */
public class FeaturesMenu extends JMenu {

    private final GameState state;
    private final JCheckBoxMenuItem dropsMasterItem;
    private final JCheckBoxMenuItem rapidFireItem;
    private final JCheckBoxMenuItem extraLifeItem;
    private final JCheckBoxMenuItem shieldRepairItem;

    public FeaturesMenu(GameState state) {
        super("Features");
        this.state = state;

        dropsMasterItem = new JCheckBoxMenuItem("Power-up drops", state.isPowerUpDropsEnabled());
        dropsMasterItem.setToolTipText(
            "When off, no power-ups fall from destroyed invaders. " +
            "Shields are also removed — they are tied to the power-up drop system.");
        dropsMasterItem.addActionListener(e -> state.setPowerUpDropsEnabled(dropsMasterItem.isSelected()));
        add(dropsMasterItem);

        MenuLayout.sectionGap(this);

        JMenu typesMenu = new JMenu("Power-up types");
        typesMenu.setToolTipText("Uncheck a type to remove it from random drops (e.g. turn off extra life pickups).");
        rapidFireItem = createTypeItem(PowerUp.PowerUpType.RAPID_FIRE, "Rapid fire");
        extraLifeItem = createTypeItem(PowerUp.PowerUpType.EXTRA_LIFE, "Extra life");
        shieldRepairItem = createTypeItem(PowerUp.PowerUpType.SHIELD_REPAIR, "Shield repair");
        typesMenu.add(rapidFireItem);
        typesMenu.add(extraLifeItem);
        typesMenu.add(shieldRepairItem);
        add(typesMenu);

        addMenuListener(new javax.swing.event.MenuListener() {
            @Override
            public void menuSelected(javax.swing.event.MenuEvent e) {
                dropsMasterItem.setSelected(state.isPowerUpDropsEnabled());
                rapidFireItem.setSelected(state.isPowerUpTypeEnabled(PowerUp.PowerUpType.RAPID_FIRE));
                extraLifeItem.setSelected(state.isPowerUpTypeEnabled(PowerUp.PowerUpType.EXTRA_LIFE));
                shieldRepairItem.setSelected(state.isPowerUpTypeEnabled(PowerUp.PowerUpType.SHIELD_REPAIR));
            }

            @Override public void menuDeselected(javax.swing.event.MenuEvent e) {}
            @Override public void menuCanceled(javax.swing.event.MenuEvent e)  {}
        });
    }

    private JCheckBoxMenuItem createTypeItem(PowerUp.PowerUpType type, String label) {
        JCheckBoxMenuItem item = new JCheckBoxMenuItem(label, state.isPowerUpTypeEnabled(type));
        item.addActionListener(e -> state.setPowerUpTypeEnabled(type, item.isSelected()));
        return item;
    }
}

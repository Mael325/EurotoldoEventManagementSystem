package ec.edu.espe.eurotoldo.view.theme;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Font;
import javax.swing.UIManager;
/**
 *
 * @author Juan Alvarez, MosQ, @ESPE
 */
public final class EurotoldoTheme {

    private EurotoldoTheme() {
    }

    public static void install() {
        System.setProperty("flatlaf.menuBarEmbedded", "false");
        FlatLightLaf.setup();
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("Component.focusWidth", 2);
        UIManager.put("Component.focusColor", AppColors.PRIMARY);
        UIManager.put("TextField.minimumHeight", 32);
        UIManager.put("ComboBox.minimumHeight", 32);
        UIManager.put("Table.rowHeight", 32);
        UIManager.put("Table.selectionBackground", AppColors.PRIMARY_LIGHT);
        UIManager.put("Table.selectionForeground", AppColors.TEXT);
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("Panel.background", AppColors.BACKGROUND);
    }
}

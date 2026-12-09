/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemacoordinacionmedica.utils;

import java.util.function.UnaryOperator;
import java.util.regex.Pattern;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;

/**
 *
 * @author zerol
 */
public final class InputFilter {
    public static final Pattern NAME_PATTERN = 
            Pattern.compile("[a-zA-ZáéíóúÁÉÍÓÚüÜñÑ\\s]*");
    public static final Pattern NUMERIC_PATTERN = 
            Pattern.compile("\\d*");
    public static final Pattern EMAIL_CHARS_PATTERN = 
            Pattern.compile("[a-zA-Z0-9@._\\-]*");
    public static final Pattern ALPHANUMERIC_PATTERN = 
            Pattern.compile("[a-zA-Z0-9áéíóúÁÉÍÓÚüÜñÑ\\s.,#\\-]*");
    public static final Pattern PASSWORD_ALLOWED_CHARS_PATTERN = 
            Pattern.compile("[A-Za-z0-9!\"#$%&/()=?¡¿*+\\-.,:;@_\\[\\]{}~^]*");
    public static final Pattern TIME_CHARS_PATTERN = Pattern.compile("[0-9:]*");
    //public static final Pattern DECIMAL_PATTERN = Pattern.compile("\\d*(\\.\\d{0,2})?");
    //public static final Pattern SECTION_RANGE_PATTERN = Pattern.compile("[1-3]?");

    private InputFilter() {
    }

    public static void applyFilter(TextInputControl inputControl, final Pattern regex, final int maxLength) {
        inputControl.setTextFormatter(new TextFormatter<>(new UnaryOperator<TextFormatter.Change>() {
            @Override
            public TextFormatter.Change apply(TextFormatter.Change change) {
                String newText = change.getControlNewText();
                if (newText.length() <= maxLength && regex.matcher(newText).matches()) {
                    return change;
                }

                return null;
            }
        }));
    }
}
/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javafx.scene.control.skin;

import com.sun.javafx.css.StyleManager;
import com.sun.javafx.scene.control.Properties;
import com.sun.javafx.scene.control.behavior.ColorPickerBehavior;
import com.sun.javafx.scene.control.behavior.ComboBoxBaseBehavior;
import com.sun.javafx.scene.control.skin.Utils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.ObservableList;
import javafx.css.CssMetaData;
import javafx.css.StyleOrigin;
import javafx.css.Styleable;
import javafx.css.StyleableBooleanProperty;
import javafx.css.StyleableDoubleProperty;
import javafx.css.StyleableProperty;
import javafx.css.StyleableStringProperty;
import javafx.css.converter.BooleanConverter;
import javafx.css.converter.SizeConverter;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.skin.ColorPalette;
import javafx.scene.control.skin.ComboBoxBaseSkin;
import javafx.scene.control.skin.ComboBoxMode;
import javafx.scene.control.skin.ComboBoxPopupControl;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import javafx.util.StringConverter;

public class ColorPickerSkin
extends ComboBoxPopupControl<Color> {
    private Label displayNode;
    private StackPane pickerColorBox;
    private Rectangle colorRect;
    private ColorPalette popupContent;
    private final ColorPickerBehavior behavior;
    BooleanProperty colorLabelVisible = new StyleableBooleanProperty(true){

        @Override
        public void invalidated() {
            if (ColorPickerSkin.this.displayNode != null) {
                if (ColorPickerSkin.this.colorLabelVisible.get()) {
                    ColorPickerSkin.this.displayNode.setText(ColorPickerSkin.colorDisplayName((Color)((ColorPicker)ColorPickerSkin.this.getSkinnable()).getValue()));
                } else {
                    ColorPickerSkin.this.displayNode.setText("");
                }
            }
        }

        @Override
        public Object getBean() {
            return ColorPickerSkin.this;
        }

        @Override
        public String getName() {
            return "colorLabelVisible";
        }

        @Override
        public CssMetaData<ColorPicker, Boolean> getCssMetaData() {
            return StyleableProperties.COLOR_LABEL_VISIBLE;
        }
    };
    private final StyleableStringProperty imageUrl = new StyleableStringProperty(){

        @Override
        public void applyStyle(StyleOrigin styleOrigin, String string) {
            super.applyStyle(styleOrigin, string);
            if (string == null) {
                if (ColorPickerSkin.this.pickerColorBox.getChildren().size() == 2) {
                    ColorPickerSkin.this.pickerColorBox.getChildren().remove(1);
                }
            } else if (ColorPickerSkin.this.pickerColorBox.getChildren().size() == 2) {
                ImageView imageView = (ImageView)ColorPickerSkin.this.pickerColorBox.getChildren().get(1);
                imageView.setImage(StyleManager.getInstance().getCachedImage(string));
            } else {
                ColorPickerSkin.this.pickerColorBox.getChildren().add(new ImageView(StyleManager.getInstance().getCachedImage(string)));
            }
        }

        @Override
        public Object getBean() {
            return ColorPickerSkin.this;
        }

        @Override
        public String getName() {
            return "imageUrl";
        }

        @Override
        public CssMetaData<ColorPicker, String> getCssMetaData() {
            return StyleableProperties.GRAPHIC;
        }
    };
    private final StyleableDoubleProperty colorRectWidth = new StyleableDoubleProperty(12.0){

        @Override
        protected void invalidated() {
            if (ColorPickerSkin.this.pickerColorBox != null) {
                ColorPickerSkin.this.pickerColorBox.requestLayout();
            }
        }

        @Override
        public CssMetaData<ColorPicker, Number> getCssMetaData() {
            return StyleableProperties.COLOR_RECT_WIDTH;
        }

        @Override
        public Object getBean() {
            return ColorPickerSkin.this;
        }

        @Override
        public String getName() {
            return "colorRectWidth";
        }
    };
    private final StyleableDoubleProperty colorRectHeight = new StyleableDoubleProperty(12.0){

        @Override
        protected void invalidated() {
            if (ColorPickerSkin.this.pickerColorBox != null) {
                ColorPickerSkin.this.pickerColorBox.requestLayout();
            }
        }

        @Override
        public CssMetaData<ColorPicker, Number> getCssMetaData() {
            return StyleableProperties.COLOR_RECT_HEIGHT;
        }

        @Override
        public Object getBean() {
            return ColorPickerSkin.this;
        }

        @Override
        public String getName() {
            return "colorRectHeight";
        }
    };
    private final StyleableDoubleProperty colorRectX = new StyleableDoubleProperty(0.0){

        @Override
        protected void invalidated() {
            if (ColorPickerSkin.this.pickerColorBox != null) {
                ColorPickerSkin.this.pickerColorBox.requestLayout();
            }
        }

        @Override
        public CssMetaData<ColorPicker, Number> getCssMetaData() {
            return StyleableProperties.COLOR_RECT_X;
        }

        @Override
        public Object getBean() {
            return ColorPickerSkin.this;
        }

        @Override
        public String getName() {
            return "colorRectX";
        }
    };
    private final StyleableDoubleProperty colorRectY = new StyleableDoubleProperty(0.0){

        @Override
        protected void invalidated() {
            if (ColorPickerSkin.this.pickerColorBox != null) {
                ColorPickerSkin.this.pickerColorBox.requestLayout();
            }
        }

        @Override
        public CssMetaData<ColorPicker, Number> getCssMetaData() {
            return StyleableProperties.COLOR_RECT_Y;
        }

        @Override
        public Object getBean() {
            return ColorPickerSkin.this;
        }

        @Override
        public String getName() {
            return "colorRectY";
        }
    };
    private static final Map<Color, String> COLOR_NAME_MAP = Map.ofEntries((Map.Entry[])new Map.Entry[]{Map.entry((Object)Color.TRANSPARENT, (Object)Properties.getColorPickerString("colorName.transparent")), Map.entry((Object)Color.BLACK, (Object)Properties.getColorPickerString("colorName.black")), Map.entry((Object)Color.BLUE, (Object)Properties.getColorPickerString("colorName.blue")), Map.entry((Object)Color.CYAN, (Object)Properties.getColorPickerString("colorName.cyan")), Map.entry((Object)Color.DARKBLUE, (Object)Properties.getColorPickerString("colorName.darkblue")), Map.entry((Object)Color.DARKCYAN, (Object)Properties.getColorPickerString("colorName.darkcyan")), Map.entry((Object)Color.DARKGRAY, (Object)Properties.getColorPickerString("colorName.darkgray")), Map.entry((Object)Color.DARKGREEN, (Object)Properties.getColorPickerString("colorName.darkgreen")), Map.entry((Object)Color.DARKMAGENTA, (Object)Properties.getColorPickerString("colorName.darkmagenta")), Map.entry((Object)Color.DARKRED, (Object)Properties.getColorPickerString("colorName.darkred")), Map.entry((Object)Color.GRAY, (Object)Properties.getColorPickerString("colorName.gray")), Map.entry((Object)Color.GREEN, (Object)Properties.getColorPickerString("colorName.green")), Map.entry((Object)Color.LIGHTBLUE, (Object)Properties.getColorPickerString("colorName.lightblue")), Map.entry((Object)Color.LIGHTCYAN, (Object)Properties.getColorPickerString("colorName.lightcyan")), Map.entry((Object)Color.LIGHTGRAY, (Object)Properties.getColorPickerString("colorName.lightgray")), Map.entry((Object)Color.LIGHTGREEN, (Object)Properties.getColorPickerString("colorName.lightgreen")), Map.entry((Object)Color.LIGHTYELLOW, (Object)Properties.getColorPickerString("colorName.lightyellow")), Map.entry((Object)Color.LIME, (Object)Properties.getColorPickerString("colorName.lime")), Map.entry((Object)Color.MAGENTA, (Object)Properties.getColorPickerString("colorName.magenta")), Map.entry((Object)Color.MAROON, (Object)Properties.getColorPickerString("colorName.maroon")), Map.entry((Object)Color.MEDIUMBLUE, (Object)Properties.getColorPickerString("colorName.mediumblue")), Map.entry((Object)Color.NAVY, (Object)Properties.getColorPickerString("colorName.navy")), Map.entry((Object)Color.OLIVE, (Object)Properties.getColorPickerString("colorName.olive")), Map.entry((Object)Color.ORANGE, (Object)Properties.getColorPickerString("colorName.orange")), Map.entry((Object)Color.PINK, (Object)Properties.getColorPickerString("colorName.pink")), Map.entry((Object)Color.PURPLE, (Object)Properties.getColorPickerString("colorName.purple")), Map.entry((Object)Color.RED, (Object)Properties.getColorPickerString("colorName.red")), Map.entry((Object)Color.TEAL, (Object)Properties.getColorPickerString("colorName.teal")), Map.entry((Object)Color.WHITE, (Object)Properties.getColorPickerString("colorName.white")), Map.entry((Object)Color.YELLOW, (Object)Properties.getColorPickerString("colorName.yellow"))});
    private static final Map<Color, String> CSS_NAME_MAP = Map.ofEntries((Map.Entry[])new Map.Entry[]{Map.entry((Object)Color.ALICEBLUE, (Object)"aliceblue"), Map.entry((Object)Color.ANTIQUEWHITE, (Object)"antiquewhite"), Map.entry((Object)Color.AQUAMARINE, (Object)"aquamarine"), Map.entry((Object)Color.AZURE, (Object)"azure"), Map.entry((Object)Color.BEIGE, (Object)"beige"), Map.entry((Object)Color.BISQUE, (Object)"bisque"), Map.entry((Object)Color.BLACK, (Object)"black"), Map.entry((Object)Color.BLANCHEDALMOND, (Object)"blanchedalmond"), Map.entry((Object)Color.BLUE, (Object)"blue"), Map.entry((Object)Color.BLUEVIOLET, (Object)"blueviolet"), Map.entry((Object)Color.BROWN, (Object)"brown"), Map.entry((Object)Color.BURLYWOOD, (Object)"burlywood"), Map.entry((Object)Color.CADETBLUE, (Object)"cadetblue"), Map.entry((Object)Color.CHARTREUSE, (Object)"chartreuse"), Map.entry((Object)Color.CHOCOLATE, (Object)"chocolate"), Map.entry((Object)Color.CORAL, (Object)"coral"), Map.entry((Object)Color.CORNFLOWERBLUE, (Object)"cornflowerblue"), Map.entry((Object)Color.CORNSILK, (Object)"cornsilk"), Map.entry((Object)Color.CRIMSON, (Object)"crimson"), Map.entry((Object)Color.CYAN, (Object)"cyan"), Map.entry((Object)Color.DARKBLUE, (Object)"darkblue"), Map.entry((Object)Color.DARKCYAN, (Object)"darkcyan"), Map.entry((Object)Color.DARKGOLDENROD, (Object)"darkgoldenrod"), Map.entry((Object)Color.DARKGRAY, (Object)"darkgray"), Map.entry((Object)Color.DARKGREEN, (Object)"darkgreen"), Map.entry((Object)Color.DARKKHAKI, (Object)"darkkhaki"), Map.entry((Object)Color.DARKMAGENTA, (Object)"darkmagenta"), Map.entry((Object)Color.DARKOLIVEGREEN, (Object)"darkolivegreen"), Map.entry((Object)Color.DARKORANGE, (Object)"darkorange"), Map.entry((Object)Color.DARKORCHID, (Object)"darkorchid"), Map.entry((Object)Color.DARKRED, (Object)"darkred"), Map.entry((Object)Color.DARKSALMON, (Object)"darksalmon"), Map.entry((Object)Color.DARKSEAGREEN, (Object)"darkseagreen"), Map.entry((Object)Color.DARKSLATEBLUE, (Object)"darkslateblue"), Map.entry((Object)Color.DARKSLATEGRAY, (Object)"darkslategray"), Map.entry((Object)Color.DARKTURQUOISE, (Object)"darkturquoise"), Map.entry((Object)Color.DARKVIOLET, (Object)"darkviolet"), Map.entry((Object)Color.DEEPPINK, (Object)"deeppink"), Map.entry((Object)Color.DEEPSKYBLUE, (Object)"deepskyblue"), Map.entry((Object)Color.DIMGRAY, (Object)"dimgray"), Map.entry((Object)Color.DODGERBLUE, (Object)"dodgerblue"), Map.entry((Object)Color.FIREBRICK, (Object)"firebrick"), Map.entry((Object)Color.FLORALWHITE, (Object)"floralwhite"), Map.entry((Object)Color.FORESTGREEN, (Object)"forestgreen"), Map.entry((Object)Color.GAINSBORO, (Object)"gainsboro"), Map.entry((Object)Color.GHOSTWHITE, (Object)"ghostwhite"), Map.entry((Object)Color.GOLD, (Object)"gold"), Map.entry((Object)Color.GOLDENROD, (Object)"goldenrod"), Map.entry((Object)Color.GRAY, (Object)"gray"), Map.entry((Object)Color.GREEN, (Object)"green"), Map.entry((Object)Color.GREENYELLOW, (Object)"greenyellow"), Map.entry((Object)Color.HONEYDEW, (Object)"honeydew"), Map.entry((Object)Color.HOTPINK, (Object)"hotpink"), Map.entry((Object)Color.INDIANRED, (Object)"indianred"), Map.entry((Object)Color.INDIGO, (Object)"indigo"), Map.entry((Object)Color.IVORY, (Object)"ivory"), Map.entry((Object)Color.KHAKI, (Object)"khaki"), Map.entry((Object)Color.LAVENDER, (Object)"lavender"), Map.entry((Object)Color.LAVENDERBLUSH, (Object)"lavenderblush"), Map.entry((Object)Color.LAWNGREEN, (Object)"lawngreen"), Map.entry((Object)Color.LEMONCHIFFON, (Object)"lemonchiffon"), Map.entry((Object)Color.LIGHTBLUE, (Object)"lightblue"), Map.entry((Object)Color.LIGHTCORAL, (Object)"lightcoral"), Map.entry((Object)Color.LIGHTCYAN, (Object)"lightcyan"), Map.entry((Object)Color.LIGHTGOLDENRODYELLOW, (Object)"lightgoldenrodyellow"), Map.entry((Object)Color.LIGHTGRAY, (Object)"lightgray"), Map.entry((Object)Color.LIGHTGREEN, (Object)"lightgreen"), Map.entry((Object)Color.LIGHTPINK, (Object)"lightpink"), Map.entry((Object)Color.LIGHTSALMON, (Object)"lightsalmon"), Map.entry((Object)Color.LIGHTSEAGREEN, (Object)"lightseagreen"), Map.entry((Object)Color.LIGHTSKYBLUE, (Object)"lightskyblue"), Map.entry((Object)Color.LIGHTSLATEGRAY, (Object)"lightslategray"), Map.entry((Object)Color.LIGHTSTEELBLUE, (Object)"lightsteelblue"), Map.entry((Object)Color.LIGHTYELLOW, (Object)"lightyellow"), Map.entry((Object)Color.LIME, (Object)"lime"), Map.entry((Object)Color.LIMEGREEN, (Object)"limegreen"), Map.entry((Object)Color.LINEN, (Object)"linen"), Map.entry((Object)Color.MAGENTA, (Object)"magenta"), Map.entry((Object)Color.MAROON, (Object)"maroon"), Map.entry((Object)Color.MEDIUMAQUAMARINE, (Object)"mediumaquamarine"), Map.entry((Object)Color.MEDIUMBLUE, (Object)"mediumblue"), Map.entry((Object)Color.MEDIUMORCHID, (Object)"mediumorchid"), Map.entry((Object)Color.MEDIUMPURPLE, (Object)"mediumpurple"), Map.entry((Object)Color.MEDIUMSEAGREEN, (Object)"mediumseagreen"), Map.entry((Object)Color.MEDIUMSLATEBLUE, (Object)"mediumslateblue"), Map.entry((Object)Color.MEDIUMSPRINGGREEN, (Object)"mediumspringgreen"), Map.entry((Object)Color.MEDIUMTURQUOISE, (Object)"mediumturquoise"), Map.entry((Object)Color.MEDIUMVIOLETRED, (Object)"mediumvioletred"), Map.entry((Object)Color.MIDNIGHTBLUE, (Object)"midnightblue"), Map.entry((Object)Color.MINTCREAM, (Object)"mintcream"), Map.entry((Object)Color.MISTYROSE, (Object)"mistyrose"), Map.entry((Object)Color.MOCCASIN, (Object)"moccasin"), Map.entry((Object)Color.NAVAJOWHITE, (Object)"navajowhite"), Map.entry((Object)Color.NAVY, (Object)"navy"), Map.entry((Object)Color.OLDLACE, (Object)"oldlace"), Map.entry((Object)Color.OLIVE, (Object)"olive"), Map.entry((Object)Color.OLIVEDRAB, (Object)"olivedrab"), Map.entry((Object)Color.ORANGE, (Object)"orange"), Map.entry((Object)Color.ORANGERED, (Object)"orangered"), Map.entry((Object)Color.ORCHID, (Object)"orchid"), Map.entry((Object)Color.PALEGOLDENROD, (Object)"palegoldenrod"), Map.entry((Object)Color.PALEGREEN, (Object)"palegreen"), Map.entry((Object)Color.PALETURQUOISE, (Object)"paleturquoise"), Map.entry((Object)Color.PALEVIOLETRED, (Object)"palevioletred"), Map.entry((Object)Color.PAPAYAWHIP, (Object)"papayawhip"), Map.entry((Object)Color.PEACHPUFF, (Object)"peachpuff"), Map.entry((Object)Color.PERU, (Object)"peru"), Map.entry((Object)Color.PINK, (Object)"pink"), Map.entry((Object)Color.PLUM, (Object)"plum"), Map.entry((Object)Color.POWDERBLUE, (Object)"powderblue"), Map.entry((Object)Color.PURPLE, (Object)"purple"), Map.entry((Object)Color.RED, (Object)"red"), Map.entry((Object)Color.ROSYBROWN, (Object)"rosybrown"), Map.entry((Object)Color.ROYALBLUE, (Object)"royalblue"), Map.entry((Object)Color.SADDLEBROWN, (Object)"saddlebrown"), Map.entry((Object)Color.SALMON, (Object)"salmon"), Map.entry((Object)Color.SANDYBROWN, (Object)"sandybrown"), Map.entry((Object)Color.SEAGREEN, (Object)"seagreen"), Map.entry((Object)Color.SEASHELL, (Object)"seashell"), Map.entry((Object)Color.SIENNA, (Object)"sienna"), Map.entry((Object)Color.SILVER, (Object)"silver"), Map.entry((Object)Color.SKYBLUE, (Object)"skyblue"), Map.entry((Object)Color.SLATEBLUE, (Object)"slateblue"), Map.entry((Object)Color.SLATEGRAY, (Object)"slategray"), Map.entry((Object)Color.SNOW, (Object)"snow"), Map.entry((Object)Color.SPRINGGREEN, (Object)"springgreen"), Map.entry((Object)Color.STEELBLUE, (Object)"steelblue"), Map.entry((Object)Color.TAN, (Object)"tan"), Map.entry((Object)Color.TEAL, (Object)"teal"), Map.entry((Object)Color.THISTLE, (Object)"thistle"), Map.entry((Object)Color.TOMATO, (Object)"tomato"), Map.entry((Object)Color.TRANSPARENT, (Object)"transparent"), Map.entry((Object)Color.TURQUOISE, (Object)"turquoise"), Map.entry((Object)Color.VIOLET, (Object)"violet"), Map.entry((Object)Color.WHEAT, (Object)"wheat"), Map.entry((Object)Color.WHITE, (Object)"white"), Map.entry((Object)Color.WHITESMOKE, (Object)"whitesmoke"), Map.entry((Object)Color.YELLOW, (Object)"yellow"), Map.entry((Object)Color.YELLOWGREEN, (Object)"yellowgreen")});

    public ColorPickerSkin(ColorPicker colorPicker) {
        super(colorPicker);
        this.behavior = new ColorPickerBehavior(colorPicker);
        this.updateComboBoxMode();
        this.registerChangeListener(colorPicker.valueProperty(), observableValue -> this.updateColor());
        this.displayNode = new Label();
        this.displayNode.getStyleClass().add("color-picker-label");
        this.displayNode.setManaged(false);
        this.pickerColorBox = new PickerColorBox();
        this.pickerColorBox.getStyleClass().add("picker-color");
        this.colorRect = new Rectangle(12.0, 12.0);
        this.colorRect.getStyleClass().add("picker-color-rect");
        this.updateColor();
        this.pickerColorBox.getChildren().add(this.colorRect);
        this.displayNode.setGraphic(this.pickerColorBox);
        if (colorPicker.isShowing()) {
            this.show();
        }
    }

    private final StringProperty imageUrlProperty() {
        return this.imageUrl;
    }

    @Override
    public void dispose() {
        super.dispose();
        if (this.behavior != null) {
            this.behavior.dispose();
        }
    }

    @Override
    protected double computePrefWidth(double d, double d2, double d3, double d4, double d5) {
        if (!this.colorLabelVisible.get()) {
            return super.computePrefWidth(d, d2, d3, d4, d5);
        }
        String string = this.displayNode.getText();
        double d6 = 0.0;
        for (String string2 : COLOR_NAME_MAP.values()) {
            this.displayNode.setText(string2);
            d6 = Math.max(d6, super.computePrefWidth(d, d2, d3, d4, d5));
        }
        this.displayNode.setText(Utils.formatHexString(Color.BLACK));
        d6 = Math.max(d6, super.computePrefWidth(d, d2, d3, d4, d5));
        this.displayNode.setText(string);
        return d6;
    }

    @Override
    protected Node getPopupContent() {
        if (this.popupContent == null) {
            this.popupContent = new ColorPalette((ColorPicker)this.getSkinnable());
            this.popupContent.setPopupControl(this.getPopup());
        }
        return this.popupContent;
    }

    @Override
    public void show() {
        super.show();
        ColorPicker colorPicker = (ColorPicker)this.getSkinnable();
        this.popupContent.updateSelection((Color)colorPicker.getValue());
    }

    @Override
    public Node getDisplayNode() {
        return this.displayNode;
    }

    @Override
    protected void layoutChildren(double d, double d2, double d3, double d4) {
        this.updateComboBoxMode();
        super.layoutChildren(d, d2, d3, d4);
    }

    @Override
    void focusLost() {
    }

    @Override
    ComboBoxBaseBehavior getBehavior() {
        return this.behavior;
    }

    private void updateComboBoxMode() {
        ObservableList<String> observableList = ((ComboBoxBase)this.getSkinnable()).getStyleClass();
        if (observableList.contains("button")) {
            this.setMode(ComboBoxMode.BUTTON);
        } else if (observableList.contains("split-button")) {
            this.setMode(ComboBoxMode.SPLITBUTTON);
        }
    }

    static String colorDisplayName(Color color) {
        if (color != null) {
            String string = COLOR_NAME_MAP.get(color);
            if (string == null) {
                string = Utils.formatHexString(color);
            }
            return string;
        }
        return null;
    }

    static String tooltipString(Color color) {
        if (color != null) {
            Object object = "";
            String string = COLOR_NAME_MAP.get(color);
            if (string != null) {
                object = (String)object + string + " ";
            }
            object = (String)object + Utils.formatHexString(color);
            String string2 = CSS_NAME_MAP.get(color);
            if (string2 != null) {
                object = (String)object + " (css: " + string2 + ")";
            }
            return object;
        }
        return null;
    }

    private void updateColor() {
        ColorPicker colorPicker = (ColorPicker)this.getSkinnable();
        this.colorRect.setFill((Paint)colorPicker.getValue());
        if (this.colorLabelVisible.get()) {
            this.displayNode.setText(ColorPickerSkin.colorDisplayName((Color)colorPicker.getValue()));
        } else {
            this.displayNode.setText("");
        }
    }

    public static List<CssMetaData<? extends Styleable, ?>> getClassCssMetaData() {
        return StyleableProperties.STYLEABLES;
    }

    @Override
    public List<CssMetaData<? extends Styleable, ?>> getCssMetaData() {
        return ColorPickerSkin.getClassCssMetaData();
    }

    @Override
    protected StringConverter<Color> getConverter() {
        return null;
    }

    @Override
    protected TextField getEditor() {
        return null;
    }

    private class PickerColorBox
    extends StackPane {
        private PickerColorBox() {
        }

        @Override
        protected void layoutChildren() {
            double d = this.snappedTopInset();
            double d2 = this.snappedLeftInset();
            double d3 = this.getWidth();
            double d4 = this.getHeight();
            double d5 = this.snappedRightInset();
            double d6 = this.snappedBottomInset();
            ColorPickerSkin.this.colorRect.setX(this.snapPositionX(ColorPickerSkin.this.colorRectX.get()));
            ColorPickerSkin.this.colorRect.setY(this.snapPositionY(ColorPickerSkin.this.colorRectY.get()));
            ColorPickerSkin.this.colorRect.setWidth(this.snapSizeX(ColorPickerSkin.this.colorRectWidth.get()));
            ColorPickerSkin.this.colorRect.setHeight(this.snapSizeY(ColorPickerSkin.this.colorRectHeight.get()));
            if (this.getChildren().size() == 2) {
                ImageView imageView = (ImageView)this.getChildren().get(1);
                Pos pos = StackPane.getAlignment(imageView);
                this.layoutInArea(imageView, d2, d, d3 - d2 - d5, d4 - d - d6, 0.0, PickerColorBox.getMargin(imageView), pos != null ? pos.getHpos() : this.getAlignment().getHpos(), pos != null ? pos.getVpos() : this.getAlignment().getVpos());
                ColorPickerSkin.this.colorRect.setLayoutX(imageView.getLayoutX());
                ColorPickerSkin.this.colorRect.setLayoutY(imageView.getLayoutY());
            } else {
                Pos pos = StackPane.getAlignment(ColorPickerSkin.this.colorRect);
                this.layoutInArea(ColorPickerSkin.this.colorRect, d2, d, d3 - d2 - d5, d4 - d - d6, 0.0, PickerColorBox.getMargin(ColorPickerSkin.this.colorRect), pos != null ? pos.getHpos() : this.getAlignment().getHpos(), pos != null ? pos.getVpos() : this.getAlignment().getVpos());
            }
        }
    }

    private static class StyleableProperties {
        private static final CssMetaData<ColorPicker, Boolean> COLOR_LABEL_VISIBLE = new CssMetaData<ColorPicker, Boolean>("-fx-color-label-visible", BooleanConverter.getInstance(), Boolean.TRUE){

            @Override
            public boolean isSettable(ColorPicker colorPicker) {
                ColorPickerSkin colorPickerSkin = (ColorPickerSkin)colorPicker.getSkin();
                return colorPickerSkin.colorLabelVisible == null || !colorPickerSkin.colorLabelVisible.isBound();
            }

            @Override
            public StyleableProperty<Boolean> getStyleableProperty(ColorPicker colorPicker) {
                ColorPickerSkin colorPickerSkin = (ColorPickerSkin)colorPicker.getSkin();
                return (StyleableProperty)((Object)colorPickerSkin.colorLabelVisible);
            }
        };
        private static final CssMetaData<ColorPicker, Number> COLOR_RECT_WIDTH = new CssMetaData<ColorPicker, Number>("-fx-color-rect-width", SizeConverter.getInstance(), (Number)12.0){

            @Override
            public boolean isSettable(ColorPicker colorPicker) {
                ColorPickerSkin colorPickerSkin = (ColorPickerSkin)colorPicker.getSkin();
                return !colorPickerSkin.colorRectWidth.isBound();
            }

            @Override
            public StyleableProperty<Number> getStyleableProperty(ColorPicker colorPicker) {
                ColorPickerSkin colorPickerSkin = (ColorPickerSkin)colorPicker.getSkin();
                return colorPickerSkin.colorRectWidth;
            }
        };
        private static final CssMetaData<ColorPicker, Number> COLOR_RECT_HEIGHT = new CssMetaData<ColorPicker, Number>("-fx-color-rect-height", SizeConverter.getInstance(), (Number)12.0){

            @Override
            public boolean isSettable(ColorPicker colorPicker) {
                ColorPickerSkin colorPickerSkin = (ColorPickerSkin)colorPicker.getSkin();
                return !colorPickerSkin.colorRectHeight.isBound();
            }

            @Override
            public StyleableProperty<Number> getStyleableProperty(ColorPicker colorPicker) {
                ColorPickerSkin colorPickerSkin = (ColorPickerSkin)colorPicker.getSkin();
                return colorPickerSkin.colorRectHeight;
            }
        };
        private static final CssMetaData<ColorPicker, Number> COLOR_RECT_X = new CssMetaData<ColorPicker, Number>("-fx-color-rect-x", SizeConverter.getInstance(), (Number)0){

            @Override
            public boolean isSettable(ColorPicker colorPicker) {
                ColorPickerSkin colorPickerSkin = (ColorPickerSkin)colorPicker.getSkin();
                return !colorPickerSkin.colorRectX.isBound();
            }

            @Override
            public StyleableProperty<Number> getStyleableProperty(ColorPicker colorPicker) {
                ColorPickerSkin colorPickerSkin = (ColorPickerSkin)colorPicker.getSkin();
                return colorPickerSkin.colorRectX;
            }
        };
        private static final CssMetaData<ColorPicker, Number> COLOR_RECT_Y = new CssMetaData<ColorPicker, Number>("-fx-color-rect-y", SizeConverter.getInstance(), (Number)0){

            @Override
            public boolean isSettable(ColorPicker colorPicker) {
                ColorPickerSkin colorPickerSkin = (ColorPickerSkin)colorPicker.getSkin();
                return !colorPickerSkin.colorRectY.isBound();
            }

            @Override
            public StyleableProperty<Number> getStyleableProperty(ColorPicker colorPicker) {
                ColorPickerSkin colorPickerSkin = (ColorPickerSkin)colorPicker.getSkin();
                return colorPickerSkin.colorRectY;
            }
        };
        private static final CssMetaData<ColorPicker, String> GRAPHIC = new CssMetaData<ColorPicker, String>("-fx-graphic", javafx.css.converter.StringConverter.getInstance()){

            @Override
            public boolean isSettable(ColorPicker colorPicker) {
                ColorPickerSkin colorPickerSkin = (ColorPickerSkin)colorPicker.getSkin();
                return !colorPickerSkin.imageUrl.isBound();
            }

            @Override
            public StyleableProperty<String> getStyleableProperty(ColorPicker colorPicker) {
                ColorPickerSkin colorPickerSkin = (ColorPickerSkin)colorPicker.getSkin();
                return colorPickerSkin.imageUrl;
            }
        };
        private static final List<CssMetaData<? extends Styleable, ?>> STYLEABLES;

        private StyleableProperties() {
        }

        static {
            ArrayList arrayList = new ArrayList(ComboBoxBaseSkin.getClassCssMetaData());
            arrayList.add(COLOR_LABEL_VISIBLE);
            arrayList.add(COLOR_RECT_WIDTH);
            arrayList.add(COLOR_RECT_HEIGHT);
            arrayList.add(COLOR_RECT_X);
            arrayList.add(COLOR_RECT_Y);
            arrayList.add(GRAPHIC);
            STYLEABLES = Collections.unmodifiableList(arrayList);
        }
    }
}


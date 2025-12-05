package com.skydss.common.core.utils.file;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.w3c.dom.Document;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

public class KmlUtils {

    private static final String KML_NAMESPACE = "http://earth.google.com/kml/2.1";

    public static Document parseKML(InputStream inputStream) throws Exception {
        // 创建 DocumentBuilderFactory 实例
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        // 设置命名空间感知
        factory.setNamespaceAware(true);
        // 创建 DocumentBuilder 实例
        DocumentBuilder builder = factory.newDocumentBuilder();
        // 创建 InputSource 并指定编码
        InputSource inputSource = new InputSource(inputStream);
        inputSource.setEncoding(StandardCharsets.UTF_8.name());
        // 解析 KML 文件
        return builder.parse(inputSource);
    }
    public static String parseGeometry(Element placemark,
                                       Map<String, Element> styleMaps, Map<String, Element> styles) {
        // 处理多边形
        Element polygon = getFirstChildElementByTagNameNS(placemark, "Polygon", KML_NAMESPACE);
        if (polygon != null) {
            return parsePolygon(polygon , placemark, styleMaps, styles);
        }

        //  处理线（可选，逻辑类似多边形）
        Element lineString = getFirstChildElementByTagNameNS(placemark, "LineString", KML_NAMESPACE);
        if (lineString != null) {
            return parseLineString(lineString, placemark, styleMaps, styles);
        }
        return null;
    }

    public static String parseLineString(Element lineString, Element placemark,
                                         Map<String, Element> styleMaps, Map<String, Element> styles) {
        // 解析坐标
        JSONArray positions = parseCoordinates(lineString);
        // 解析样式颜色
      ColorInfo colorInfo = parseStyle(placemark, styleMaps, styles);
        // 构建metadata
        JSONObject metadata = new JSONObject();
        metadata.put("positions", positions);
        metadata.put("color", colorInfo.lineColor);
        // 线没有填充色，这里可以不设置或者设置为透明
        metadata.put("fillColor", "rgba(0, 0, 0, 0)");
        return metadata.toString();
    }

    public static String parsePolygon(Element polygon, Element placemark,
                                      Map<String, Element> styleMaps, Map<String, Element> styles) {
        // 解析坐标
        JSONArray positions = parseCoordinates(polygon);
        // 解析样式颜色
        ColorInfo colorInfo = parseStyle(placemark, styleMaps, styles);
        // 构建metadata
        JSONObject metadata = new JSONObject();
        metadata.put("positions", positions);
        metadata.put("color", colorInfo.lineColor);
        metadata.put("fillColor", colorInfo.fillColor);

        return metadata.toString();
    }

    public static ColorInfo parseStyle(Element placemark, Map<String, Element> styleMaps,
                                       Map<String, Element> styles) {
        String styleUrl = getElementText(placemark, "styleUrl", KML_NAMESPACE);
        String styleId = styleUrl.startsWith("#") ? styleUrl.substring(1) : styleUrl;
        // 解析StyleMap
        Element styleMap = styleMaps.get(styleId);
        if (styleMap != null) {
            String normalStyleUrl = getNormalStyleUrl(styleMap);
            if (normalStyleUrl != null) {
                styleId = normalStyleUrl.startsWith("#") ? normalStyleUrl.substring(1) : normalStyleUrl;
            }
        }
        // 解析Style
        Element style = styles.get(styleId);
        String fillColor = "ff0000ff"; // 默认填充色
        String lineColor = "ff0000ff"; // 默认线条色
        if (style != null) {
            Element polyStyle = getFirstChildElementByTagNameNS(style, "PolyStyle", KML_NAMESPACE);
            if (polyStyle != null) {
                Element colorElement = getFirstChildElementByTagNameNS(polyStyle, "color", KML_NAMESPACE);
                if (colorElement != null) {
                    fillColor = colorElement.getTextContent().trim();
                }
            }
            Element lineStyle = getFirstChildElementByTagNameNS(style, "LineStyle", KML_NAMESPACE);
            if (lineStyle != null) {
                Element colorElement = getFirstChildElementByTagNameNS(lineStyle, "color", KML_NAMESPACE);
                if (colorElement != null) {
                    lineColor = colorElement.getTextContent().trim();
                }
            }
        }
        return new ColorInfo(
                kmlColorToRgba(lineColor),
                kmlColorToRgba(fillColor)
        );
    }

    public static JSONArray parseCoordinates(Element geometry) {
        Element coordsElement = getFirstChildElementByTagNameNS(geometry, "coordinates", KML_NAMESPACE);
        String coordsText = coordsElement.getTextContent().trim();
        JSONArray positions = new JSONArray();
        Arrays.stream(coordsText.split("[\\s\\n]+"))
                .filter(p -> !p.isEmpty())
                .forEach(p -> {
                    String[] parts = p.split(",");
                    double x = Double.parseDouble(parts[0]);
                    double y = Double.parseDouble(parts[1]);
                    double z = Double.parseDouble(parts[2]) * 1000;
                    positions.add(Map.of("longitude", x, "latitude", y, "height", z));
                });
        return positions;
    }

    public static Map<String, Element> parseStyleMaps(Document document) {
        Map<String, Element> styleMaps = new HashMap<>();
        NodeList nodes = document.getElementsByTagNameNS(KML_NAMESPACE, "StyleMap");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element styleMap = (Element) nodes.item(i);
            styleMaps.put(styleMap.getAttribute("id"), styleMap);
        }
        return styleMaps;
    }

    public static Map<String, Element> parseStyles(Document document) {
        Map<String, Element> styles = new HashMap<>();
        NodeList nodes = document.getElementsByTagNameNS(KML_NAMESPACE, "Style");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element style = (Element) nodes.item(i);
            styles.put(style.getAttribute("id"), style);
        }
        return styles;
    }

    public static String getNormalStyleUrl(Element styleMap) {
        NodeList pairs = styleMap.getElementsByTagNameNS(KML_NAMESPACE, "Pair");
        for (int i = 0; i < pairs.getLength(); i++) {
            Element pair = (Element) pairs.item(i);
            if ("normal".equals(getElementText(pair, "key", KML_NAMESPACE))) {
                return getElementText(pair, "styleUrl", KML_NAMESPACE);
            }
        }
        return null;
    }

    public static String kmlColorToRgba(String kmlColor) {
        if (kmlColor == null || kmlColor.length() < 2) {
            // 如果输入为空或者长度小于2，使用默认颜色
            kmlColor = "ff0000ff";
        }
        kmlColor = kmlColor.length() == 8 ? kmlColor : "ff" + kmlColor;
        int alpha = Integer.parseInt(kmlColor.substring(0, 2), 16);
        int blue = Integer.parseInt(kmlColor.substring(2, 4), 16);
        int green = Integer.parseInt(kmlColor.substring(4, 6), 16);
        int red = Integer.parseInt(kmlColor.substring(6, 8), 16);
        double a = alpha / 255.0;
        return String.format("rgba(%d, %d, %d, %.2f)", red, green, blue, a);
    }

    public static String getElementText(Element parent, String tagName, String namespace) {
        NodeList nodes = parent.getElementsByTagNameNS(namespace, tagName);
        return nodes.getLength() > 0 ? nodes.item(0).getTextContent().trim() : "";
    }

    public static Element getFirstChildElementByTagNameNS(Element parent, String tagName, String namespace) {
        NodeList nodes = parent.getElementsByTagNameNS(namespace, tagName);
        return nodes.getLength() > 0 ? (Element) nodes.item(0) : null;
    }

    static class ColorInfo {

        String lineColor;   // LineStyle 颜色（边框色）
        String fillColor;   // PolyStyle 颜色（填充色）

        public ColorInfo(String lineColor, String fillColor) {
            this.lineColor = lineColor;
            this.fillColor = fillColor;
        }
    }
}

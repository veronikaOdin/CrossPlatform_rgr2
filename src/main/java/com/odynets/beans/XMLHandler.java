package com.odynets.beans;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;

public class XMLHandler {

    public static void exportToXML(DataSheet ds, File file) throws Exception {
        DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
        Document doc = docBuilder.newDocument();

        Element rootElement = doc.createElement("datasheet");
        doc.appendChild(rootElement);

        for (DataPoint p : ds.getPoints()) {
            Element data = doc.createElement("data");
            rootElement.appendChild(data);

            Element x = doc.createElement("x");
            x.appendChild(doc.createTextNode(String.valueOf(p.getX())));
            data.appendChild(x);

            Element y = doc.createElement("y");
            y.appendChild(doc.createTextNode(String.valueOf(p.getY())));
            data.appendChild(y);
        }

        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

        DOMSource source = new DOMSource(doc);
        StreamResult result = new StreamResult(file);
        transformer.transform(source, result);
    }

    public static DataSheet importFromXML(File file) throws Exception {
        DataSheet ds = new DataSheet();
        SAXParserFactory factory = SAXParserFactory.newInstance();
        SAXParser saxParser = factory.newSAXParser();

        DefaultHandler handler = new DefaultHandler() {
            String currentTag = "";
            double currentX = 0;
            double currentY = 0;

            public void startElement(String uri, String localName, String qName, Attributes attributes) {
                currentTag = qName;
            }

            public void characters(char ch[], int start, int length) {
                String val = new String(ch, start, length).trim();
                if (!val.isEmpty()) {
                    try {
                        if (currentTag.equals("x")) currentX = Double.parseDouble(val);
                        if (currentTag.equals("y")) currentY = Double.parseDouble(val);
                    } catch (NumberFormatException ignored) {}
                }
            }

            public void endElement(String uri, String localName, String qName) {
                if (qName.equals("data")) {
                    ds.addPoint(new DataPoint(currentX, currentY));
                }
                currentTag = "";
            }
        };

        saxParser.parse(file, handler);
        return ds;
    }
}

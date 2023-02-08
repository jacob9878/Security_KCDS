package com.secrab.na.util;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.TransformerFactoryConfigurationError;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

public class DOMUtil {
	
	//private static String FILE_NAME = "D:\\★.개인문서/config.xml";
	private static String FILE_NAME = "/home/secrab/na_guard/cert/config.xml";
	
	public static String getFILE_NAME() {
		return FILE_NAME;
	}

	public static void setFILE_NAME(String fILE_NAME) {
		FILE_NAME = fILE_NAME;
	}
	
	public DOMUtil() {
		// TODO Auto-generated constructor stub
	}
	
	public DOMUtil(String fileName) {
		setFILE_NAME(fileName);
	}

	public static HashMap<String, String> getConfig(String type, String key) 
	{
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		DocumentBuilder documentBuilder = null;
		HashMap<String, String> ret = new HashMap<String, String>();
		
		try {
			documentBuilder = factory.newDocumentBuilder();
			Document document = documentBuilder.parse(new File(FILE_NAME));
			
			//root node 구하기
			Element root = document.getDocumentElement();
			// root의 속성확인
			if ( root.getNodeName().equals("config") ) {
				NodeList childeren = root.getChildNodes(); // 자식 노드 목록 get
				for(int i = 0; i < childeren.getLength(); i++){
					Node node = childeren.item(i);
					if(node.getNodeType() == Node.ELEMENT_NODE){ // 해당 노드의 종류 판정(Element일 때)
						Element ele = (Element)node;
						String nodeName = ele.getNodeName();
						if( nodeName.equals(type)){
							NodeList childeren2 = ele.getChildNodes();
							for(int a = 0; a < childeren2.getLength(); a++){
								Node node2 = childeren2.item(a);
								if(node2.getNodeType() == Node.ELEMENT_NODE){
									Element ele2 = (Element)node2;
									if ( ele2.getNodeName().equals(key)) {
										ret.put(key, ele2.getTextContent());
									}
									else if (key.equals("all")) {
										ret.put(ele2.getNodeName(), ele2.getTextContent());
									}
								}
							}
						}
					}
				}
			}
		} catch (ParserConfigurationException e) {
			e.printStackTrace();
		} catch (SAXException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return ret;
	}
	
	public static int setConfig(String type, String key, String value) 
	{
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		DocumentBuilder documentBuilder = null;
		int ret = 0;
		
		try {
			documentBuilder = factory.newDocumentBuilder();
			Document document = documentBuilder.parse(new File(FILE_NAME));
			
			//root node 구하기
			Element root = document.getDocumentElement();
			// root의 속성확인
			if ( root.getNodeName().equals("config") ) {
				NodeList childeren = root.getChildNodes(); // 자식 노드 목록 get
				for(int i = 0; i < childeren.getLength(); i++){
					Node node = childeren.item(i);
					if(node.getNodeType() == Node.ELEMENT_NODE){ // 해당 노드의 종류 판정(Element일 때)
						Element ele = (Element)node;
						String nodeName = ele.getNodeName();
						if( nodeName.equals(type)){
							NodeList childeren2 = ele.getChildNodes();
							for(int a = 0; a < childeren2.getLength(); a++){
								Node node2 = childeren2.item(a);
								if(node2.getNodeType() == Node.ELEMENT_NODE){
									Element ele2 = (Element)node2;
									if ( ele2.getNodeName().equals(key)) {
										ret = 1;
										ele2.setTextContent(value);
									}
								}
							}
						}
					}
				}
			}
			Transformer xformer = TransformerFactory.newInstance().newTransformer();
			xformer.transform(new DOMSource(document), new StreamResult(new File(FILE_NAME)));
			
		} catch (ParserConfigurationException e) {
			e.printStackTrace();
		} catch (SAXException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		} catch (TransformerConfigurationException e) {
			e.printStackTrace();
		} catch (TransformerFactoryConfigurationError e) {
			e.printStackTrace();
		} catch (TransformerException e) {
			e.printStackTrace();
		}
		return ret;
	}
	
	public static void main(String[] args)
	{
		HashMap<String, String> config = new HashMap<String, String>();
		config = getConfig("na_maria", "id");
		System.out.println(config.toString());
		config = getConfig("na_maria", "all");
		System.out.println(config.toString());
		setConfig("na_maria", "id", "kraacKumF9uurwe5DwfAsw==");
	}
}

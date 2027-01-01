/*
 * Copyright 2005 Elliotte Rusty Harold
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are
 * met:
 * 
 *   * Redistributions of source code must retain the above copyright
 *     notice, this list of conditions and the following disclaimer.
 * 
 *   * Redistributions in binary form must reproduce the above copyright
 *     notice, this list of conditions and the following disclaimer in the
 *     documentation and/or other materials provided with the distribution.
 * 
 *   * Neither the name of the Jaxen Project nor the names of its
 *     contributors may be used to endorse or promote products derived 
 *     from this software without specific prior written permission.
 * 
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS
 * IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED
 * TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A
 * PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER
 * OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL,
 * EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO,
 * PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
 * PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF
 * LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING
 * NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 *
 * ====================================================================
 * This software consists of voluntary contributions made by many 
 * individuals on behalf of the Jaxen Project and was originally 
 * created by bob mcwhirter <bob@werken.com> and 
 * James Strachan <jstrachan@apache.org>.  For more information on the 
 * Jaxen Project, please see <https://github.com/jaxen-xpath/jaxen/>.
 */

package org.jaxen.test;

import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import junit.framework.TestCase;

import org.jaxen.FunctionCallException;
import org.jaxen.JaxenException;
import org.jaxen.XPath;
import org.jaxen.dom.DOMXPath;
import org.jaxen.dom.DocumentNavigator;
import org.jaxen.function.StringFunction;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/**
 * @author Elliotte Rusty Harold
 */
public class StringTest extends TestCase {

    private Document doc;
    
    public void setUp() throws ParserConfigurationException
    {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        doc = builder.newDocument();
    }


    public StringTest(String name) {
        super(name);
    }

    public void testAdjacentDomTextAndCDataFormOneXPathTextNode() throws JaxenException {
        Element root = doc.createElementNS(null, "root");
        doc.appendChild(root);
        Node first = root.appendChild(doc.createTextNode("a"));
        root.appendChild(doc.createCDATASection("b"));
        root.appendChild(doc.createTextNode("c"));
        Node marker = root.appendChild(doc.createComment("separator"));
        root.appendChild(doc.createTextNode("d"));

        List<?> nodes = new DOMXPath("text()").selectNodes(root);
        assertEquals(2, nodes.size());
        assertSame(first, nodes.get(0));
        assertSame(first, new DOMXPath("preceding-sibling::text()[1]").selectSingleNode(marker));
        assertEquals("abc", new DOMXPath("string(text()[1])").evaluate(root));
        assertEquals("abcd", new DOMXPath("string(.)").evaluate(root));
        assertEquals(5, root.getChildNodes().getLength());
    }

    public void testEmptyDomTextDoesNotCreateAnXPathTextNode() throws JaxenException {
        Element root = doc.createElementNS(null, "root");
        doc.appendChild(root);
        root.appendChild(doc.createTextNode(""));
        assertTrue(new DOMXPath("text()").selectNodes(root).isEmpty());
    }

    // test case for JAXEN-55
    public void testStringFunctionOperatesOnFirstNodeInDocumentOrder() 
      throws JaxenException {
        
        XPath xpath = new DOMXPath("string(//x)");
        org.w3c.dom.Element a = doc.createElementNS("", "a");
        org.w3c.dom.Element b = doc.createElementNS("", "b");
        doc.appendChild(a);
        a.appendChild(b);
        org.w3c.dom.Element x2 = doc.createElementNS("", "x");
        org.w3c.dom.Element x3 = doc.createElementNS("", "x");
        org.w3c.dom.Element x4 = doc.createElementNS("", "x");
        a.appendChild(x4);
        b.appendChild(x2);
        b.appendChild(x3);
        x2.appendChild(doc.createTextNode("2"));
        x3.appendChild(doc.createTextNode("3"));
        x4.appendChild(doc.createTextNode("4"));
        
        List<?> result = xpath.selectNodes(doc);
        assertEquals(1, result.size());
        assertEquals("2", result.get(0));
        
    }
    
    public void testStringValueOfComment() 
      throws JaxenException {
        
        XPath xpath = new DOMXPath("string(/a/comment())");
        org.w3c.dom.Element a = doc.createElementNS("", "a");
        doc.appendChild(a);
        a.appendChild(doc.createComment("data"));
        
        String result = (String) xpath.evaluate(doc);
        assertEquals("data", result);
        
    }
    
    public void testStringValueOfNull() {
        assertEquals("", StringFunction.evaluate(null, null));
    }
    
    public void testStringValueOfNullWithNonNullNavigator() {
        assertEquals("", StringFunction.evaluate(null, new DocumentNavigator()));
    }
    
    public void testStringValueOfNamespaceNode() 
      throws JaxenException {
        
        XPath xpath = new DOMXPath("string(/a/namespace::node())");
        org.w3c.dom.Element a = doc.createElementNS("", "a");
        doc.appendChild(a);
        
        String result = (String) xpath.evaluate(doc);
        assertEquals("http://www.w3.org/XML/1998/namespace", result);
        
    }
    
    public void testSmallNumbersDontUseExponentialNotation() throws JaxenException {
        XPath xpath = new DOMXPath("string(0.0000003)");
        String result = (String) xpath.evaluate(null);
        assertEquals("0.0000003", result);
    }

    public void testBigNumbersDontUseExponentialNotation() throws JaxenException {
        XPath xpath = new DOMXPath("string(100000000.5)");
        String result = (String) xpath.evaluate(null);
        assertEquals("100000000.5", result);
    }

    public void testStringOfInfinity() throws JaxenException {
        XPath xpath = new DOMXPath("string(1 div 0)");
        String result = (String) xpath.evaluate(null);
        assertEquals("Infinity", result);
    }

    public void testStringOfNegativeInfinity() throws JaxenException {
        XPath xpath = new DOMXPath("string(-1 div 0)");
        String result = (String) xpath.evaluate(null);
        assertEquals("-Infinity", result);
    }

    public void testStringOfNegativeZero() throws JaxenException {
        XPath xpath = new DOMXPath("string(-0)");
        String result = (String) xpath.evaluate(null);
        assertEquals("0", result);
    }

    public void testIntegersAreFormattedAsInts() throws JaxenException {
        XPath xpath = new DOMXPath("string(12)");
        String result = (String) xpath.evaluate(null);
        assertEquals("12", result);
    } 

    public void testStringFunctionRequiresAtMostOneArgument() 
      throws JaxenException {
        
        XPath xpath = new DOMXPath("string('a', 1)");
        
        try {
            xpath.selectNodes(doc);
            fail("Allowed string function with two arguments");
        }
        catch (FunctionCallException ex) {
            assertNotNull(ex.getMessage());
        }
        
    }
    
    public void testStringValueOfDeeplyNestedElement() throws JaxenException {

        XPath xpath = new DOMXPath("string(/a)");

        org.w3c.dom.Element root = doc.createElementNS("", "a");
        doc.appendChild(root);
        org.w3c.dom.Element current = root;
        for (int i = 0; i < 6000; i++) {
            org.w3c.dom.Element child = doc.createElementNS("", "a");
            current.appendChild(child);
            current = child;
        }
        current.appendChild(doc.createTextNode("value"));

        String result = (String) xpath.evaluate(doc);
        assertEquals("value", result);
    }

    public void testTinyNumbersRetainSignificantDigits() throws JaxenException {
        String decimal = "0.00000000000000000000000000000000125";
        assertEquals(decimal, new DOMXPath("string(" + decimal + ")").evaluate(doc));
        String smallest = StringFunction.evaluate(Double.valueOf(Double.MIN_VALUE), null);
        assertTrue(smallest.startsWith("0."));
        assertEquals(Double.MIN_VALUE, Double.parseDouble(smallest), 0.0);
    }

    public void testTinyNegativeNumberDoesNotBecomeNegativeZero() throws JaxenException {
        String decimal = "-0.0000000000000000000000000000000000000001";
        assertEquals(decimal, new DOMXPath("string(" + decimal + ")").evaluate(doc));
        assertEquals(Double.valueOf(-1e-40),
                new DOMXPath("number(string(" + decimal + "))").evaluate(doc));
    }
}

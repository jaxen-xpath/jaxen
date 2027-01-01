/*
 * Copyright 2005 Elliotte Rusty Harold.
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

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import junit.framework.TestCase;

import org.jaxen.JaxenException;
import org.jaxen.XPath;
import org.jaxen.dom.DOMXPath;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * @author Elliotte Rusty Harold
 */
public class ArithmeticTest extends TestCase {

    private Document doc;
    
    public void setUp() throws ParserConfigurationException
    {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        doc = builder.newDocument();
        Element a = doc.createElementNS("", "a");
        doc.appendChild(a);
    }


    public ArithmeticTest(String name) {
        super(name);
    }

    public void testNumbersThatBeginWithADecimalPoint() 
      throws JaxenException {
        XPath xpath = new DOMXPath(".5 > .4");
        Boolean result = (Boolean) xpath.evaluate(doc);
        assertTrue(result.booleanValue());
        
    }    

    
   public void testNumbersThatBeginWithADecimalPoint2() 
      throws JaxenException {
        
        XPath xpath = new DOMXPath(".3 <= .4 <= 1.1");
        Boolean result = (Boolean) xpath.evaluate(doc);
        assertTrue(result.booleanValue());
        
    }    

   public void testLeftAssociativityOfLessThanOrEqual() 
      throws JaxenException {
        
        XPath xpath = new DOMXPath(".3 <= .4 <= 0.9");
        Boolean result = (Boolean) xpath.evaluate(doc);
        assertFalse(result.booleanValue());
        
    }    
   

   public void testNegativeZeroNotEqualsZero() 
      throws JaxenException {
        
        XPath xpath = new DOMXPath("0 != -0");
        Boolean result = (Boolean) xpath.evaluate(doc);
        assertFalse(result.booleanValue());
        
   }    
   
   
   public void testNegativeZeroEqualsZero() 
      throws JaxenException {
        
        XPath xpath = new DOMXPath("0 = -0");
        Boolean result = (Boolean) xpath.evaluate(doc);
        assertTrue(result.booleanValue());
        
   }    
   
   
   public void testZeroNotGreaterThanNegativeZero() 
      throws JaxenException {
     
     XPath xpath = new DOMXPath("0 > -0");
     Boolean result = (Boolean) xpath.evaluate(doc);
     assertFalse(result.booleanValue());
     
   } 
   
   public void testZeroGreaterThanOrEqualsToNegativeZero() 
       throws JaxenException {
  
      XPath xpath = new DOMXPath("0 >= -0");
      Boolean result = (Boolean) xpath.evaluate(doc);
      assertTrue(result.booleanValue());
      
   } 

    public void testZeroLessThanOrEqualToNegativeZero()
       throws JaxenException {

      XPath xpath = new DOMXPath("0 <= -0");
      Boolean result = (Boolean) xpath.evaluate(doc);
      assertTrue(result.booleanValue());

   } 

   
   public void testNegativeZeroNotLessThanZero() 
      throws JaxenException {
     
     XPath xpath = new DOMXPath("-0 < 0");
     Boolean result = (Boolean) xpath.evaluate(doc);
     assertFalse(result.booleanValue());
     
   }   
   
   
   public void testAdditionPreservesNegativeZero() 
      throws JaxenException {
       
       XPath xpath = new DOMXPath("string(1 div (-0 + -0))");
       String result = (String) xpath.evaluate(doc);
       assertEquals("-Infinity", result);
       
   }   


   public void testNaNNotEqualsString() 
      throws JaxenException {
        
        XPath xpath = new DOMXPath("(0.0 div 0.0) != 'foo'");
        Boolean result = (Boolean) xpath.evaluate(doc);
        assertTrue(result.booleanValue());
        
   }    
   

   public void testNaNEqualsString() 
      throws JaxenException {
        
        XPath xpath = new DOMXPath("(0.0 div 0.0) = 'foo'");
        Boolean result = (Boolean) xpath.evaluate(doc);
        assertFalse(result.booleanValue());
        
   }  
   
   public void testEqualityPrecedence() 
      throws JaxenException {
        
        XPath xpath = new DOMXPath("1.5 = 2.3 = 2.3");
        Boolean result = (Boolean) xpath.evaluate(doc);
        assertFalse(result.booleanValue());
        
   }  

    
    // XPath 1.0 section 3.7
    public void testOperatorNamesAsElementNames() throws JaxenException {
        Element root = doc.getDocumentElement();
        Element child = doc.createElementNS(null, "div");
        root.appendChild(child);
        child.appendChild(doc.createTextNode("3"));
        assertEquals(Double.valueOf(1), new DOMXPath("div div div").evaluate(root));
        assertEquals(Double.valueOf(2), new DOMXPath("8 mod child :: div").evaluate(root));
    }

    public void testWildcardOnBothSidesOfMultiplication() throws JaxenException {
        Element root = doc.getDocumentElement();
        Element child = doc.createElementNS(null, "value");
        root.appendChild(child);
        child.appendChild(doc.createTextNode("3"));
        assertEquals(Double.valueOf(9), new DOMXPath("***").evaluate(root));
    }
}

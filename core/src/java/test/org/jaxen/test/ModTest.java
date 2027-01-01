/*
 * Copyright 2000-2002 bob mcwhirter & James Strachan.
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

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.jaxen.JaxenException;
import org.jaxen.dom.DOMXPath;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import junit.framework.TestCase;

/**
 * <p>
 *  Test for the remainder function.
 * </p>
 * 
 * @author Elliotte Rusty Harold
 * @version 1.1.1
 */
public class ModTest extends TestCase
{

    public void testModofNonIntegers() 
      throws JaxenException, ParserConfigurationException {
        
        DOMXPath xpath = new DOMXPath("5.5 mod 2.5");
        
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        Document doc = factory.newDocumentBuilder().newDocument();
        Element root = doc.createElement("root");
        doc.appendChild(root);
        
        Double result = (Double) xpath.evaluate(doc);
        assertEquals(0.5, result.doubleValue(), 0.000001);
        
    }
 
    // XPath 1.0 section 3.5 uses truncating division for mod.
    public void testRemainderWithSignedOperands() throws JaxenException {
        assertEquals(Double.valueOf(1), new DOMXPath("7 mod 2").evaluate(null));
        assertEquals(Double.valueOf(1), new DOMXPath("5 mod 2").evaluate(null));
        assertEquals(Double.valueOf(1), new DOMXPath("5 mod -2").evaluate(null));
        assertEquals(Double.valueOf(-1), new DOMXPath("-5 mod 2").evaluate(null));
        assertEquals(Double.valueOf(-1), new DOMXPath("-5 mod -2").evaluate(null));
        assertEquals(Double.valueOf(-0.0), new DOMXPath("-4 mod 2").evaluate(null));
        assertEquals(Double.NaN, new DOMXPath("5 mod 0").evaluate(null));
    }
}

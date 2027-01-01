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

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import junit.framework.TestCase;

import org.jaxen.FunctionCallException;
import org.jaxen.JaxenException;
import org.jaxen.XPath;
import org.jaxen.dom.DOMXPath;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * @author Elliotte Rusty Harold
 */
public class SumTest extends TestCase {

    private Document doc;
    
    public void setUp() throws ParserConfigurationException
    {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        doc = builder.newDocument();
        doc.appendChild(doc.createElement("root"));
    }


    public SumTest(String name) {
        super(name);
    }

    public void testSumOfNumber() throws JaxenException
    {
        try
        {
            XPath xpath = new DOMXPath( "sum(3)" );
            xpath.selectNodes( doc );
            fail("sum of non-node-set");
        }
        catch (FunctionCallException e) 
        {
            assertEquals("The argument to the sum function must be a node-set", e.getMessage());
        }
    }    

    public void testSumNoArguments() throws JaxenException
    {
        try
        {
            XPath xpath = new DOMXPath( "sum()" );
            xpath.selectNodes( doc );
            fail("sum of nothing");
        }
        catch (FunctionCallException e)
        {
            assertEquals("sum() requires one argument.", e.getMessage());
        }
    }    

    public void testSumOfEmptyNodeSetIsZero() throws JaxenException
    {
        assertEquals(Double.valueOf(0), new DOMXPath("sum(/*/*)").evaluate(doc));
    }

    public void testSumConvertsEachNodeStringValue() throws JaxenException
    {
        Element root = doc.getDocumentElement();
        root.setAttributeNS(null, "a", " 1.5 ");
        root.setAttributeNS(null, "b", "-.5");
        XPath sum = new DOMXPath("sum(@*)");
        assertEquals(Double.valueOf(1), sum.evaluate(root));

        root.setAttributeNS(null, "c", "1e2");
        assertEquals(Double.NaN, sum.evaluate(root));
    }
}

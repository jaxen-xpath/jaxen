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

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.jaxen.JaxenException;
import org.jaxen.SimpleVariableContext;
import org.jaxen.UnresolvableException;
import org.jaxen.dom.DOMXPath;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import junit.framework.TestCase;

/**
 * <p>
 *  Test for function context.
 * </p>
 * 
 * @author Elliotte Rusty Harold
 * @version 1.1b9
 */
public class VariableContextTest extends TestCase
{

    private Document doc;
    
    public void setUp() throws ParserConfigurationException {
        
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        doc = factory.newDocumentBuilder().newDocument();
        Element root = doc.createElementNS("http://www.example.org/", "root");
        doc.appendChild(root);
        root.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns", "http://www.example.org/");
              
    }
    
 
    public void testUnknownVariablePrefixCannotMatchUnqualifiedBinding() throws JaxenException {
        SimpleVariableContext variables = new SimpleVariableContext();
        variables.setVariableValue("x", "plain");
        DOMXPath xpath = new DOMXPath("$missing:x");
        xpath.setVariableContext(variables);
        try {
            xpath.evaluate(doc);
            fail("Resolved an unknown prefix to an unqualified variable");
        }
        catch (UnresolvableException expected) {
            assertTrue(expected.getMessage().contains("missing"));
        }
    }

    public void testUnresolvableVariable() throws JaxenException {
        
        DOMXPath xpath = new DOMXPath("$a/root");
        
        try {
            xpath.evaluate(doc);
            fail("Evaluated nonexistent variable");
        }
        catch (UnresolvableException ex) {
            assertEquals("Variable a", ex.getMessage());
        }
        
    }
 
    public void testGetVariableContext() throws JaxenException {      
        DOMXPath xpath = new DOMXPath("/root/child");
        assertNotNull(xpath.getVariableContext());
    }
 
    public void testSetNamespacelessVariable() throws JaxenException { 
        SimpleVariableContext context = new SimpleVariableContext();
        context.setVariableValue("foo", "bar");
        assertEquals("bar", context.getVariableValue("", "", "foo"));
    }
 
    public void testVariableBindingsUseExpandedNames() throws JaxenException {
        SimpleVariableContext variables = new SimpleVariableContext();
        variables.setVariableValue("x", "plain");
        variables.setVariableValue("urn:test", "x", "qualified");
        DOMXPath xpath = new DOMXPath("concat($a:x, '/', $b:x, '/', $x)");
        xpath.addNamespace("a", "urn:test");
        xpath.addNamespace("b", "urn:test");
        xpath.setVariableContext(variables);
        assertEquals("qualified/qualified/plain", xpath.evaluate(doc));
    }
}

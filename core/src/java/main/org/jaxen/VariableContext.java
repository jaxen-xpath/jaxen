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


package org.jaxen;

/**
 * Resolves variable bindings within an XPath expression.
 *
 * <p>
 * Variables within an XPath expression are denoted using
 * notation such as <code>$varName</code> or
 * <code>$nsPrefix:varName</code>, and may
 * refer to a <code>Boolean</code>, <code>Double</code>, <code>String</code>,
 * node-set (<code>List</code>), or individual XML node.
 * </p>
 * <p>The Java value returned by
 * {@link #getVariableValue} determines the variable's XPath 1.0 type.</p>
 *
 * <ul>
 * <li>{@link String} represents an XPath string, even when the text
 * consists entirely of digits.</li>
 * <li>{@link Boolean} represents an XPath boolean.</li>
 * <li>{@link Double} represents an XPath number.</li>
 * <li>A {@link java.util.List} of nodes represents an XPath node-set.
 * Use nodes from the object model of the XPath expression, such as DOM
 * nodes for a DOM XPath. An empty list represents an empty node-set.</li>
 * </ul>
 *
 * <p>A single XML node can also serve as the starting point of a path
 * such as <code>$book/title</code>. Use {@link java.util.Collections#singletonList}
 * to bind a one-node set for functions such as <code>count($book)</code>.</p>
 *
 * <p>XPath 1.0 has no integer type. All XPath numbers are double-precision
 * floating-point values. Only bind numeric variables to <code>double</code>
 * (which Java boxes as <code>Double</code>) or <code>Double</code>.
 * For example, given <code>double n = 3;</code>, calling
 * <code>variables.setVariableValue("n", n)</code> binds a <code>Double</code>
 * and <code>$n + 1</code> evaluates to 4.</p>
 *
 * <p>It is possible for different implementations of this interface to bind additional
 * Java types to these basic XPath 1.0 types. For instance, it could also bind integers to
 * doubles or application specific classes to lists of nodes. However, in normal usage
 * only these four types should be returned by <code>getVariableValue()</code>.
 * A context should convert the input type to one of these four types before returning it.
 * </p>
 *
 * <p>It is possible to return arbitrary object types from <code>getVariableValue()</code> but
 * such a type would only be conumable by an extension function that was built to expect it.
 * Using a non-standard type anywhere other than a custom extension function
 * will lead to an exception at runtime when the variable is evaluated. 
 * </p>
 *
 * <p>
 * A variable may be assigned the <code>null</code> value,
 * but referencing an unbound variable (one that this context does not know about)
 * causes an {@link UnresolvableException} to be thrown.
 * </p>
 *
 * @author <a href="mailto:bob@werken.com">bob mcwhirter</a>
 * @author <a href="mailto:jstrachan@apache.org">James Strachan</a>
 * @see SimpleVariableContext
 * @see NamespaceContext
 */
public interface VariableContext
{
    /**
     * An implementation should return the value of an XPath variable
     * based on the namespace URI and local name of the variable-reference
     * expression.
     *
     * <p>
     * It must not use the prefix parameter to select a variable,
     * because a prefix could be bound to any namespace. The prefix parameter
     * should only be used for debugging output or other generated information.
     * The prefix may otherwise be ignored.
     * </p>
     *
     * @param namespaceURI the namespace URI to which the prefix parameter
     *     is bound in the XPath expression. If the variable reference expression has no prefix,
     *     the namespace URI is <code>null</code>.
     * @param prefix the prefix used in the variable reference expression. This value is ignored and has no effect.
     * @param localName the local name of the variable-reference expression. If there is no prefix, then this is
     *     the whole name of the variable.
     * @return the variable's value as a String, Double, Boolean, or List of nodes. This can be <code>null</code>.
     * @throws UnresolvableException when the variable cannot be resolved
     */
    Object getVariableValue(String namespaceURI, String prefix, String localName)
        throws UnresolvableException;
}

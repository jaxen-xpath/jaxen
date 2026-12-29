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
 * <p>Use <code>$name</code> or <code>$prefix:name</code> to refer to a
 * variable in an XPath expression. The Java value returned by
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
 * floating-point values. Bind numeric variables using only <code>double</code>
 * (which Java boxes as <code>Double</code>) or <code>Double</code>.
 * For example, given <code>double n = 3;</code>, calling
 * <code>variables.setVariableValue("n", n)</code> binds a <code>Double</code>
 * and <code>$n + 1</code> evaluates to 4.</p>
 *
 * <p>Calling <code>variables.setVariableValue("n", 3)</code> directly
 * binds an <code>Integer</code>. Some expressions accept other
 * {@link Number} implementations. For example, <code>item[$n]</code>
 * selects the third item with either binding. With an <code>Integer</code>,
 * however, <code>item[position() = $n]</code> selects no items and
 * <code>$n + 1</code> evaluates to <code>NaN</code>.</p>
 *
 * <p>
 * A variable may validly be assigned the <code>null</code> value,
 * but an unbound variable (one that this context does not know about)
 * should cause an {@link UnresolvableException} to be thrown.
 * </p>
 *
 * <p>
 * Implementations of this interface should implement <code>Serializable</code>.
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
     * because a prefix could be bound to any namespace; the prefix parameter
     * could be used in debugging output or other generated information.
     * The prefix may otherwise be ignored.
     * </p>
     *
     * @param namespaceURI  the namespace URI to which the prefix parameter
     *                       is bound in the XPath expression. If the variable
     *                       reference expression had no prefix, the namespace
     *                       URI is <code>null</code>.
     * @param prefix        the prefix that was used in the variable reference
     *                       expression; this value is ignored and has no effect
     * @param localName     the local name of the variable-reference
     *                       expression. If there is no prefix, then this is
     *                       the whole name of the variable.
     * @return  the variable's value (which can be <code>null</code>)
     * @throws UnresolvableException  when the variable cannot be resolved
     */
    Object getVariableValue( String namespaceURI,
                                    String prefix,
                                    String localName )
        throws UnresolvableException;
}

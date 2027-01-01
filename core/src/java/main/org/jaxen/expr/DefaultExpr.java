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



package org.jaxen.expr;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.jaxen.JaxenException;
import org.jaxen.util.SingleObjectIterator;
import org.jaxen.Context;
import org.jaxen.UnresolvableException;

abstract class DefaultExpr implements Expr
{
    // Jaxen permits a single XML node as a variable value as well as a List.
    static List asNodeSet(Object value) throws JaxenException
    {
        if (value instanceof String || value instanceof Number || value instanceof Boolean)
        {
            throw new JaxenException("A predicate or location path requires a node-set");
        }
        return convertToList(value);
    }

    public Expr simplify()
    {
        return this;
    }

    static public Iterator convertToIterator(Object obj)
    {
        if ( obj instanceof Iterator )
        {
            return (Iterator) obj;
        }

        if ( obj instanceof List )
        {
            return ((List)obj).iterator();
        }

        return new SingleObjectIterator( obj );
    }

    static public List convertToList(Object obj)
    {
        if ( obj instanceof List )
        {
            return (List) obj;
        }

        return Collections.singletonList(obj);
    }

    static String resolvePrefix(Context context, String prefix) throws UnresolvableException
    {
        // Unprefixed variables and functions never use the default namespace.
        if (prefix == null || prefix.length() == 0) return null;
        String uri = context.translateNamespacePrefixToUri(prefix);
        if (uri == null) {
            throw new UnresolvableException("XPath expression uses unbound namespace prefix " + prefix);
        }
        return uri;
    }
}

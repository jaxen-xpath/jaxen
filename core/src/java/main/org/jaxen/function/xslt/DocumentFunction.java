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


package org.jaxen.function.xslt;

import java.util.List;

import org.jaxen.Context;
import org.jaxen.Function;
import org.jaxen.FunctionCallException;
import org.jaxen.Navigator;
import org.jaxen.function.StringFunction;

/**
 * The Jaxen extension function <code>document(url)</code> loads an XML document.
 * It converts its single argument to a string using the XPath <code>string()</code>
 * function and passes that string unchanged to the context navigator's
 * {@link Navigator#getDocument(String)} method.
 * On success, the function returns the parsed document node in the navigator's
 * object model (for example, an <code>org.w3c.dom.Document</code> for DOM).
 * When the entire XPath expression is <code>document(url)</code>,
 * <code>XPath.evaluate()</code> returns a node-set represented by a list
 * containing that one document node.
 *
 * <p>Use an absolute URL. Relative URL resolution depends on the navigator's
 * <code>getDocument</code> method. Most navigators resolve relative URLs
 * against the current working directory, so the same relative URL can
 * identify different documents depending on where the application starts.</p>
 *
 *  @author <a href="mailto:jstrachan@apache.org">James Strachan</a>
 */
public class DocumentFunction implements Function
{

    public Object call(Context context,
                       List args) throws FunctionCallException
    {
        if (args.size() == 1)
        {
            Navigator nav = context.getNavigator();

            String    url = StringFunction.evaluate( args.get( 0 ),
                                                     nav );

            return evaluate( url,
                             nav );
        }

        throw new FunctionCallException( "document() requires one argument." );
    }

    public static Object evaluate(String url,
                                  Navigator nav) throws FunctionCallException
    {
        return nav.getDocument( url );
    }
}

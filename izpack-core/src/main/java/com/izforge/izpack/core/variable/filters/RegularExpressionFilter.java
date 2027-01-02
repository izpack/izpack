/*
 * IzPack - Copyright 2026-2027 Julien Ponge, All Rights Reserved.
 *
 * http://izpack.org/
 * http://izpack.codehaus.org/
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.izforge.izpack.core.variable.filters;

import com.izforge.izpack.api.data.ValueFilter;
import com.izforge.izpack.api.regex.RegularExpressionProcessor;
import com.izforge.izpack.api.substitutor.VariableSubstitutor;
import com.izforge.izpack.core.regex.RegularExpressionProcessorImpl;

import java.io.Serial;
import java.util.Objects;

public class RegularExpressionFilter implements ValueFilter
{
    @Serial
    private static final long serialVersionUID = -6817518878070930751L;

    public String regexp;
    public String select;
    public String replace;
    public String defaultValue;
    public Boolean caseSensitive;
    public Boolean global;

    public RegularExpressionFilter(String regexp, String select, String replace,
            String defaultValue, Boolean caseSensitive, Boolean global)
    {
        this.regexp = regexp;
        this.select = select;
        this.replace = replace;
        this.defaultValue = defaultValue;
        this.caseSensitive = caseSensitive;
        this.global = global;
    }

    public RegularExpressionFilter(String regexp, String select, String defaultValue,
            Boolean caseSensitive)
    {
        this(regexp, select, null, defaultValue, caseSensitive, null);
    }

    public RegularExpressionFilter(String regexp, String replace, String defaultValue,
            Boolean caseSensitive, Boolean global)
    {
        this(regexp, null, replace, defaultValue, caseSensitive, global);
    }

    @Override
    public void validate() throws Exception
    {
        if (this.regexp == null || this.regexp.isEmpty())
        {
            throw new IllegalArgumentException("No or empty regular expression defined");
        }
        if (this.select == null && this.replace == null)
        {
            throw new IllegalArgumentException(
                    "Exactly one of both select or replace expression required");
        }
        if (this.select != null && this.replace != null)
        {
            throw new IllegalArgumentException(
                    "Expected only one of both select or replace expression");
        }
    }

    public String getRegexp()
    {
        return regexp;
    }

    public void setRegexp(String regexp)
    {
        this.regexp = regexp;
    }

    public String getSelect()
    {
        return select;
    }

    public void setSelect(String select)
    {
        this.select = select;
    }

    public String getReplace()
    {
        return replace;
    }

    public void setReplace(String replace)
    {
        this.replace = replace;
    }

    public String getDefaultValue()
    {
        return defaultValue;
    }

    public void setDefaultValue(String defaultValue)
    {
        this.defaultValue = defaultValue;
    }

    public Boolean getCaseSensitive()
    {
        return caseSensitive;
    }

    public void setCaseSensitive(Boolean caseSensitive)
    {
        this.caseSensitive = caseSensitive;
    }

    public Boolean getGlobal()
    {
        return global;
    }

    public void setGlobal(Boolean global)
    {
        this.global = global;
    }

    @Override
    public String filter(String value, VariableSubstitutor... substitutors) throws Exception
    {
        String _replace = replace, _select = select, _regexp = regexp, _defaultValue = defaultValue;
        for (VariableSubstitutor substitutor : substitutors)
        {
            if (_replace != null)
            {
                _replace = substitutor.substitute(_replace);
            }
            if (_select != null)
            {
                _select = substitutor.substitute(_select);
            }
            if (_regexp != null)
            {
                _regexp = substitutor.substitute(_regexp);
            }
            if (_defaultValue != null)
            {
                _defaultValue = substitutor.substitute(_defaultValue);
            }
        }
        RegularExpressionProcessor processor = new RegularExpressionProcessorImpl();
        processor.setInput(value);
        processor.setRegexp(_regexp);
        processor.setCaseSensitive(caseSensitive);
        if (_select != null)
        {
            processor.setSelect(_select);
        }
        else if (_replace != null)
        {
            processor.setReplace(_replace);
            processor.setGlobal(global);
        }

        processor.setDefaultValue(_defaultValue);
        return processor.execute();
    }

    @Override
    public String toString()
    {
        return "(regexp: " + regexp + ", replace: " + replace + ", select: " + select
                + ", default: " + defaultValue + ", casesensitive: " + caseSensitive + ", global: "
                + global + ")";
    }

    @Override
    public boolean equals(Object obj)
    {
        if (obj instanceof RegularExpressionFilter regularExpressionFilter)
        {
            String compareRegexp = regularExpressionFilter.getRegexp();
            String compareReplace = regularExpressionFilter.getReplace();
            String compareSelect = regularExpressionFilter.getSelect();
            String compareDefaultValue = regularExpressionFilter.getDefaultValue();
            return regexp != null ? regexp.equals(compareRegexp)
                    : compareRegexp == null && replace != null ? replace.equals(compareReplace)
                            : compareReplace == null && select != null
                                    ? select.equals(compareSelect)
                                    : compareSelect == null && defaultValue != null
                                            ? defaultValue.equals(compareDefaultValue)
                                            : compareDefaultValue == null
                                                    && Boolean.valueOf(caseSensitive)
                                                            .equals(regularExpressionFilter
                                                                    .getCaseSensitive())
                                                    && Boolean.valueOf(global).equals(
                                                            regularExpressionFilter.getGlobal());
        }
        return false;
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(regexp, replace, select, defaultValue, caseSensitive, global);
    }
}

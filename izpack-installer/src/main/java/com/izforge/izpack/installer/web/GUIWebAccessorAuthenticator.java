/*
 * IzPack - Copyright 2027 Julien Ponge, All Rights Reserved.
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
package com.izforge.izpack.installer.web;

import javax.swing.*;
import java.awt.*;
import java.net.InetAddress;
import java.net.PasswordAuthentication;

/**
 * GUI-based implementation of {@link WebAccessorAuthenticator}.
 */
public class GUIWebAccessorAuthenticator implements WebAccessorAuthenticator
{
    private Component parent;
    private JPanel passwordPanel;
    private JLabel promptLabel;
    private JTextField nameField;
    private JPasswordField passField;

    private JPanel proxyPanel;
    private JLabel errorLabel;
    private JTextField hostField;
    private JTextField portField;

    public GUIWebAccessorAuthenticator(Component parent)
    {
        this.parent = parent;
    }

    @Override
    public PasswordAuthentication getPasswordAuthentication(String prompt, InetAddress addr)
    {
        JPanel panel = getPasswordPanel();
        if (addr != null)
        {
            prompt += " (" + addr.getHostName() + ")";
        }
        promptLabel.setText(prompt);
        int result = JOptionPane.showConfirmDialog(parent, panel, "Enter Password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (result != JOptionPane.OK_OPTION)
        {
            return null;
        }

        return new PasswordAuthentication(nameField.getText(), passField.getPassword());
    }

    @Override
    public boolean askProxySettings(String errorMessage)
    {
        JPanel panel = getProxyPanel();
        errorLabel.setText(errorMessage);
        while (true)
        {
            int result = JOptionPane.showConfirmDialog(parent, panel, "Proxy Configuration",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (result != JOptionPane.OK_OPTION)
            {
                return false;
            }

            String host = null;
            String port = null;

            try
            {
                InetAddress addr = InetAddress.getByName(hostField.getText());
                host = addr.getHostName();
            }
            catch (Exception x)
            {
                errorLabel.setText("Unable to resolve Host");
                Toolkit.getDefaultToolkit().beep();
            }

            try
            {
                if (host != null)
                {
                    port = Integer.valueOf(portField.getText()).toString();
                }
            }
            catch (NumberFormatException x)
            {
                errorLabel.setText("Invalid Port");
                Toolkit.getDefaultToolkit().beep();
            }

            if (host != null && port != null)
            {
                System.setProperty("proxySet", "true");
                System.setProperty("proxyHost", host);
                System.setProperty("proxyPort", port);
                return true;
            }
        }
    }

    private JPanel getProxyPanel()
    {
        if (proxyPanel == null)
        {
            proxyPanel = new JPanel(new BorderLayout(5, 5));

            errorLabel = new JLabel();

            JPanel fields = new JPanel(new GridLayout(2, 2));
            String hostDefaultValue = System.getProperty("proxyHost", "");
            String portDefaultValue = System.getProperty("proxyPort", "");
            hostField = new JTextField(hostDefaultValue);
            portField = new JTextField(portDefaultValue);
            JLabel host = new JLabel("Host: "); // TODO: i18n
            JLabel port = new JLabel("Port: "); // TODO: i18n
            fields.add(host);
            fields.add(hostField);
            fields.add(port);
            fields.add(portField);

            JLabel exampleLabel = new JLabel("e.g. host=\"gatekeeper.example.com\" port=\"80\"");

            proxyPanel.add(errorLabel, BorderLayout.NORTH);
            proxyPanel.add(fields, BorderLayout.CENTER);
            proxyPanel.add(exampleLabel, BorderLayout.SOUTH);
        }
        proxyPanel.validate();

        return proxyPanel;
    }

    private JPanel getPasswordPanel()
    {
        if (passwordPanel == null)
        {
            passwordPanel = new JPanel(new BorderLayout(5, 5));

            promptLabel = new JLabel();

            JPanel fields = new JPanel(new GridLayout(2, 2));
            nameField = new JTextField();
            passField = new JPasswordField();
            JLabel name = new JLabel("Name: "); // TODO: i18n
            JLabel pass = new JLabel("Password: "); // TODO: i18n
            fields.add(name);
            fields.add(nameField);
            fields.add(pass);
            fields.add(passField);

            passwordPanel.add(promptLabel, BorderLayout.NORTH);
            passwordPanel.add(fields, BorderLayout.CENTER);
        }
        passField.setText("");

        return passwordPanel;
    }
}

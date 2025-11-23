package org.example.marknote.util;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MarkdownRenderer {

    public static void render(JTextPane textPane, String markdown) {
        textPane.setText("");
        StyledDocument doc = textPane.getStyledDocument();
        
        Style defaultStyle = textPane.getStyle(StyleContext.DEFAULT_STYLE);
        StyleConstants.setFontSize(defaultStyle, 14);
        
        Style heading1 = textPane.addStyle("Heading1", defaultStyle);
        StyleConstants.setFontSize(heading1, 24);
        StyleConstants.setBold(heading1, true);

        Style heading2 = textPane.addStyle("Heading2", defaultStyle);
        StyleConstants.setFontSize(heading2, 20);
        StyleConstants.setBold(heading2, true);

        Style heading3 = textPane.addStyle("Heading3", defaultStyle);
        StyleConstants.setFontSize(heading3, 16);
        StyleConstants.setBold(heading3, true);

        Style listStyle = textPane.addStyle("List", defaultStyle);
        StyleConstants.setLeftIndent(listStyle, 20);

        Style codeBlockStyle = textPane.addStyle("CodeBlock", defaultStyle);
        StyleConstants.setFontFamily(codeBlockStyle, "Monospaced");
        StyleConstants.setBackground(codeBlockStyle, new Color(240, 240, 240));
        StyleConstants.setFontSize(codeBlockStyle, 12);
        
        Style inlineCodeStyle = textPane.addStyle("InlineCode", defaultStyle);
        StyleConstants.setFontFamily(inlineCodeStyle, "Monospaced");
        StyleConstants.setBackground(inlineCodeStyle, new Color(240, 240, 240));
        StyleConstants.setFontSize(inlineCodeStyle, 12);
        
        Style tableStyle = textPane.addStyle("Table", defaultStyle);
        StyleConstants.setFontFamily(tableStyle, "Monospaced");
        
        Style boldStyle = textPane.addStyle("Bold", defaultStyle);
        StyleConstants.setBold(boldStyle, true);
        
        Style italicStyle = textPane.addStyle("Italic", defaultStyle);
        StyleConstants.setItalic(italicStyle, true);
        
        Style linkStyle = textPane.addStyle("Link", defaultStyle);
        StyleConstants.setForeground(linkStyle, new Color(0, 102, 204));
        StyleConstants.setUnderline(linkStyle, true);
        
        Style hrStyle = textPane.addStyle("HR", defaultStyle);
        StyleConstants.setForeground(hrStyle, Color.GRAY);

        String[] lines = markdown.split("\n");
        boolean inCodeBlock = false;

        try {
            for (String line : lines) {
                if (line.trim().startsWith("```")) {
                    inCodeBlock = !inCodeBlock;
                    if (!inCodeBlock) {
                        doc.insertString(doc.getLength(), "\n", defaultStyle);
                    }
                    continue;
                }

                if (inCodeBlock) {
                    doc.insertString(doc.getLength(), line + "\n", codeBlockStyle);
                    continue;
                }
                
                if (line.trim().equals("---") || line.trim().equals("***")) {
                    doc.insertString(doc.getLength(), "─────────────────────────────────────────────\n", hrStyle);
                    continue;
                }

                if (line.startsWith("# ")) {
                    renderInlineFormatting(doc, line.substring(2), heading1, inlineCodeStyle);
                    doc.insertString(doc.getLength(), "\n", defaultStyle);
                } else if (line.startsWith("## ")) {
                    renderInlineFormatting(doc, line.substring(3), heading2, inlineCodeStyle);
                    doc.insertString(doc.getLength(), "\n", defaultStyle);
                } else if (line.startsWith("### ")) {
                    renderInlineFormatting(doc, line.substring(4), heading3, inlineCodeStyle);
                    doc.insertString(doc.getLength(), "\n", defaultStyle);
                } else if (line.trim().startsWith("- ") || line.trim().startsWith("* ")) {
                    doc.insertString(doc.getLength(), "• ", listStyle);
                    renderInlineFormatting(doc, line.trim().substring(2), listStyle, inlineCodeStyle);
                    doc.insertString(doc.getLength(), "\n", defaultStyle);
                } else if (line.trim().matches("^\\d+\\..*")) {
                    renderInlineFormatting(doc, line.trim(), listStyle, inlineCodeStyle);
                    doc.insertString(doc.getLength(), "\n", defaultStyle);
                } else if (line.trim().startsWith("|")) {
                    doc.insertString(doc.getLength(), line + "\n", tableStyle);
                } else {
                    renderInlineFormatting(doc, line, defaultStyle, inlineCodeStyle);
                    doc.insertString(doc.getLength(), "\n", defaultStyle);
                }
            }
        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }
    
    private static void renderInlineFormatting(StyledDocument doc, String text, Style baseStyle, 
                                                Style inlineCodeStyle) throws BadLocationException {
        int pos = 0;
        
        Pattern pattern = Pattern.compile(
            "`([^`]+)`|" +                      // Inline code
            "\\*\\*([^*]+)\\*\\*|" +           // Bold **text**
            "__([^_]+)__|" +                    // Bold __text__
            "\\*([^*]+)\\*|" +                 // Italic *text*
            "_([^_]+)_|" +                     // Italic _text_
                    "\\[([^]]+)]\\(([^)]+)\\)"    // Link [text](url)
        );
        
        Matcher matcher = pattern.matcher(text);
        
        while (matcher.find()) {
            if (matcher.start() > pos) {
                doc.insertString(doc.getLength(), text.substring(pos, matcher.start()), baseStyle);
            }
            
            if (matcher.group(1) != null) {
                doc.insertString(doc.getLength(), matcher.group(1), inlineCodeStyle);
            } else if (matcher.group(2) != null) {
                Style combinedBold = doc.addStyle("TempBold", baseStyle);
                StyleConstants.setBold(combinedBold, true);
                doc.insertString(doc.getLength(), matcher.group(2), combinedBold);
            } else if (matcher.group(3) != null) {
                Style combinedBold = doc.addStyle("TempBold2", baseStyle);
                StyleConstants.setBold(combinedBold, true);
                doc.insertString(doc.getLength(), matcher.group(3), combinedBold);
            } else if (matcher.group(4) != null) {
                Style combinedItalic = doc.addStyle("TempItalic", baseStyle);
                StyleConstants.setItalic(combinedItalic, true);
                doc.insertString(doc.getLength(), matcher.group(4), combinedItalic);
            } else if (matcher.group(5) != null) {
                Style combinedItalic = doc.addStyle("TempItalic2", baseStyle);
                StyleConstants.setItalic(combinedItalic, true);
                doc.insertString(doc.getLength(), matcher.group(5), combinedItalic);
            } else if (matcher.group(6) != null && matcher.group(7) != null) {
                Style combinedLink = doc.addStyle("TempLink", baseStyle);
                StyleConstants.setForeground(combinedLink, new Color(0, 102, 204));
                StyleConstants.setUnderline(combinedLink, true);
                doc.insertString(doc.getLength(), matcher.group(6), combinedLink);
            }
            
            pos = matcher.end();
        }
        
        if (pos < text.length()) {
            doc.insertString(doc.getLength(), text.substring(pos), baseStyle);
        }
    }
}

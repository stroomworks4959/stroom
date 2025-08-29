/*
 * Copyright 2016 Crown Copyright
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

package stroom.welcome.client.view;

import stroom.welcome.client.presenter.WelcomePresenter.WelcomeView;
import stroom.widget.util.client.HtmlBuilder;

import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.HasText;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.SimplePanel;
import com.google.gwt.user.client.ui.Widget;
import com.google.inject.Inject;
import com.gwtplatform.mvp.client.ViewImpl;

public class WelcomeViewImpl extends ViewImpl implements WelcomeView {

    private final Widget widget;
    @UiField
    SimplePanel html;
    @UiField
    Label userIdentity;
    @UiField
    Label displayName;
    @UiField
    Label fullName;
    @UiField
    Label buildVersion;
    @UiField
    Label buildDate;
    @UiField
    Label upDate;
    @UiField
    Label nodeName;

    @Inject
    public WelcomeViewImpl(final Binder binder) {
        widget = binder.createAndBindUi(this);
    }

    @Override
    public Widget asWidget() {
        return widget;
    }

    @Override
    public void setHTML(final String h) {
        if ("<!--WELCOME-->".equals(h)) {
            HtmlBuilder builder = new HtmlBuilder();

            String[][] data = {
                    {"Service0", "Operation0", "0", "1200", "Service0 Operation0, the first operation"},
                    {"Service1", "Operation1", "500", "200", "Service1 Operation1, the second operation"},
                    {"Service2", "Operation2", "400", "300", "Service2 Operation2, the third operation"},
                    {"Service3", "Operation3", "800", "300", "Service3 Operation3, the fourth operation"},
                    {"Service4", "Operation4", "300", "100", "Service4 Operation4, the fifth operation"}
            };

            java.util.Arrays.sort(data, java.util.Comparator.comparingInt(a -> Integer.parseInt(a[2])));

            String[] colors = {
                    "#DC5800", "#FF8737"
            };

            int numRows = data.length;
            double chartWidth = 1000.0;
            double barHeight = 0.04 * chartWidth;
            double barPadding = 12;
            int extraRows = 1;
            double chartHeight = (numRows + extraRows) * barHeight + (numRows + extraRows - 1) * barPadding + 0.12 * chartWidth;
            double chartPx = chartWidth;
            double chartPadding = 20;
            double labelAreaWidth = 0.18 * chartWidth;
            double marginLeft = labelAreaWidth;
            double width = marginLeft + chartPx + 0.01 * chartWidth;

            int maxEnd = 0;
            for (String[] row : data) {
                int start = Integer.parseInt(row[2]);
                int duration = Integer.parseInt(row[3]);
                maxEnd = Math.max(maxEnd, start + duration);
            }
            double scaleX = (chartPx - 2 * chartPadding) / maxEnd;

            builder.appendTrustedString(
                    "<div style=\"background:#222; border:1px solid #444; border-radius:0.6vw; " +
                    "padding:1vw; margin:1vw 0; box-shadow:0 0.1vw 0.4vw #0002; max-width:100%;\">"
            );

            builder.appendTrustedString("<h1 style=\"color:#fff; font-size:1.3vw;\">About Stroom</h1>");
            builder.appendTrustedString("<p style=\"color:#eee; font-size:1vw;\">Stroom is designed to receive data from multiple systems.</p>");
            builder.appendTrustedString("<hr style=\"border:0; border-top:0.07vw solid #444; margin:1vw 0;\">");

            builder.appendTrustedString(
                    "<div style=\"max-width:100%; overflow-x:auto;\">" +
                    "<div style=\"background:#181818; border:0.1vw solid #555; border-radius:0.5vw; padding:1vw; max-width:100%; position:relative;\">"
            );

            // CSS for hover highlight and dimming
            builder.appendTrustedString(
                    "<style>"
                    + ".gantt-bars:hover .gantt-bar { opacity: 0.3; transition: opacity 0.2s; }"
                    + ".gantt-bar:hover { opacity: 1 !important; }"
                    + "</style>"
            );

            builder.appendTrustedString("<svg class=\"gantt-bars\" width=\"100%\" height=\"" + chartHeight + "\" viewBox=\"0 0 " + width + " " + chartHeight + "\">");

            int interval = 200;
            double y1 = 0.01 * chartHeight + 0.03 * chartHeight;
            double scaleY = chartHeight - 0.006 * chartWidth;
            double gridEndY = (numRows + extraRows) * barHeight + (numRows + extraRows - 1) * barPadding + 0.01 * chartHeight;
            for (int t = 0; t <= maxEnd; t += interval) {
                double x = marginLeft + ((double)t / maxEnd * (chartPx));
                builder.appendTrustedString("<line x1=\"" + x + "\" y1=\"" + y1 + "\" x2=\"" + x + "\" y2=\"" + gridEndY + "\" stroke=\"#444\" stroke-width=\"1\"/>");
                builder.appendTrustedString("<text x=\"" + x + "\" y=\"" + scaleY + "\" font-size=\"0.9vw\" fill=\"#bbb\" text-anchor=\"middle\">" + t + "</text>");
            }

            for (int i = 0; i < numRows; i++) {
                int start = Integer.parseInt(data[i][2]);
                int duration = Integer.parseInt(data[i][3]);
                int end = start + duration;
                double y = i * (barHeight + barPadding) + 0.04 * chartHeight + chartPadding;
                String barColor = colors[i % colors.length];

                double scaledStart = start * scaleX;
                double scaledWidth = duration * scaleX;
                if (end == maxEnd) {
                    scaledWidth = (chartPx - 2 * chartPadding) - scaledStart;
                }

                // bar with SVG <title> for tooltip
                builder.appendTrustedString(
                        "<rect class=\"gantt-bar\" x=\"" + (marginLeft + chartPadding + scaledStart) + "\" y=\"" + y +
                        "\" width=\"" + scaledWidth + "\" height=\"" + (barHeight - 0.005 * chartWidth) +
                        "\" rx=\"0.3vw\" fill=\"" + barColor + "\"/>"
                        + "<title>" + escapeHtml(data[i][1]) + ": " + escapeHtml(data[i][4]) + "</title>"
                );

                // y-axis label
                builder.appendTrustedString(
                        "<text x=\"" + (labelAreaWidth - 5) + "\" y=\"" + (y + barHeight / 2) +
                        "\" font-size=\"0.9vw\" fill=\"#ccc\" dominant-baseline=\"middle\" text-anchor=\"end\" " +
                        "style=\"font-family:monospace; letter-spacing:0.05em;\">" +
                        escapeHtml(data[i][0]) + ": " + escapeHtml(data[i][1]) + "</text>"
                );
            }
            builder.appendTrustedString("</svg>");
            builder.appendTrustedString("</div></div>");
            builder.appendTrustedString("</div>");

            html.getElement().setInnerHTML(builder.toSafeHtml().asString());
        } else {
            html.getElement().setInnerHTML(h);
        }
    }

    // Utility to escape HTML for SVG <title> and text
    private String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    @Override
    public HasText getBuildDate() {
        return buildDate;
    }

    @Override
    public HasText getBuildVersion() {
        return buildVersion;
    }

    @Override
    public HasText getUpDate() {
        return upDate;
    }

    @Override
    public HasText getNodeName() {
        return nodeName;
    }

    @Override
    public HasText getUserIdentity() {
        return userIdentity;
    }

    @Override
    public Label getDisplayName() {
        return displayName;
    }

    @Override
    public Label getFullName() {
        return fullName;
    }


    // --------------------------------------------------------------------------------


    public interface Binder extends UiBinder<Widget, WelcomeViewImpl> {

    }
}

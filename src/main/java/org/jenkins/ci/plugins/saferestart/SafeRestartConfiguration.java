/*
 * The MIT License
 *
 * Copyright (c) 2010-2011, Seiji Sogabe, Jesse Farinacci
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package org.jenkins.ci.plugins.saferestart;

import edu.umd.cs.findbugs.annotations.CheckForNull;
import edu.umd.cs.findbugs.annotations.NonNull;
import hudson.Extension;
import hudson.ExtensionList;
import hudson.Util;
import hudson.util.FormValidation;
import jenkins.model.GlobalConfiguration;
import jenkins.model.Jenkins;
import org.jenkinsci.Symbol;
import org.kohsuke.stapler.DataBoundSetter;
import org.kohsuke.stapler.QueryParameter;
import org.kohsuke.stapler.verb.POST;

/**
 * Global settings of the plugin, shown under Manage Jenkins, System.
 */
@Extension
@Symbol("safeRestart")
public final class SafeRestartConfiguration extends GlobalConfiguration {

    /**
     * Upper bound on configured drain timeout (1 year in minutes) to prevent arithmetic overflow.
     */
    public static final int MAX_DRAIN_TIMEOUT_MINUTES = 525_600;

    private boolean waitForRunningBuilds;
    private int drainTimeoutMinutes;
    private DrainTimeoutAction drainTimeoutAction = DrainTimeoutAction.CANCEL;

    public SafeRestartConfiguration() {
        load();
    }

    public static SafeRestartConfiguration get() {
        return ExtensionList.lookupSingleton(SafeRestartConfiguration.class);
    }

    /**
     * @return true if the plugin's "Restart Safely" links use {@link RestartDrain} instead of the
     *     core safe restart
     */
    public boolean isWaitForRunningBuilds() {
        return waitForRunningBuilds;
    }

    @DataBoundSetter
    public void setWaitForRunningBuilds(boolean waitForRunningBuilds) {
        this.waitForRunningBuilds = waitForRunningBuilds;
        save();
    }

    /**
     * @return maximum number of minutes to wait for running builds during a drain before taking
     *     {@link #getDrainTimeoutAction()}, or {@code 0} for no timeout
     */
    public int getDrainTimeoutMinutes() {
        return clampTimeoutMinutes(drainTimeoutMinutes);
    }

    @DataBoundSetter
    public void setDrainTimeoutMinutes(int drainTimeoutMinutes) {
        this.drainTimeoutMinutes = clampTimeoutMinutes(drainTimeoutMinutes);
        save();
    }

    /**
     * @return action taken when a drain timeout expires while builds are still running; never null
     */
    @NonNull
    public DrainTimeoutAction getDrainTimeoutAction() {
        return drainTimeoutAction != null ? drainTimeoutAction : DrainTimeoutAction.CANCEL;
    }

    @DataBoundSetter
    public void setDrainTimeoutAction(@CheckForNull DrainTimeoutAction drainTimeoutAction) {
        this.drainTimeoutAction = drainTimeoutAction != null ? drainTimeoutAction : DrainTimeoutAction.CANCEL;
        save();
    }

    @POST
    public FormValidation doCheckDrainTimeoutMinutes(@QueryParameter String value) {
        if (!Jenkins.get().hasPermission(Jenkins.ADMINISTER)) {
            return FormValidation.ok();
        }
        String trimmed = Util.fixEmptyAndTrim(value);
        if (trimmed == null) {
            return FormValidation.ok();
        }
        try {
            int minutes = Integer.parseInt(trimmed);
            if (minutes < 0 || minutes > MAX_DRAIN_TIMEOUT_MINUTES) {
                return FormValidation.error(
                        Messages.SafeRestartConfiguration_invalidTimeout(MAX_DRAIN_TIMEOUT_MINUTES));
            }
            return FormValidation.ok();
        } catch (NumberFormatException e) {
            return FormValidation.error(Messages.SafeRestartConfiguration_invalidTimeout(MAX_DRAIN_TIMEOUT_MINUTES));
        }
    }

    static int clampTimeoutMinutes(int minutes) {
        if (minutes <= 0) {
            return 0;
        }
        return Math.min(minutes, MAX_DRAIN_TIMEOUT_MINUTES);
    }

    @NonNull
    @Override
    public String getDisplayName() {
        return Messages.SafeRestartConfiguration_displayName();
    }
}

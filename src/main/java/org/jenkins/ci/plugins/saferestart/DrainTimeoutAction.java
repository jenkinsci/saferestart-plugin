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
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */

package org.jenkins.ci.plugins.saferestart;

import edu.umd.cs.findbugs.annotations.NonNull;

/**
 * Action taken when a {@link RestartDrain} timeout expires while builds are still running.
 */
public enum DrainTimeoutAction {
    /**
     * Cancel the pending restart and resume held-back builds in the queue.
     */
    CANCEL,

    /**
     * Fall back to Jenkins core {@code safeRestart}, entering quiet-down and pausing durable
     * Pipeline builds at their next safe point.
     */
    SAFE_RESTART;

    @NonNull
    public String getDisplayName() {
        return switch (this) {
            case CANCEL -> Messages.DrainTimeoutAction_cancel();
            case SAFE_RESTART -> Messages.DrainTimeoutAction_safeRestart();
        };
    }
}

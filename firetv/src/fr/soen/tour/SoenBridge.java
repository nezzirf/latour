package fr.soen.tour;

import android.webkit.JavascriptInterface;
import android.widget.Toast;

/* Ce que le jeu (JavaScript) peut demander à l'application : l'état des touches. */
public class SoenBridge implements Runnable {
    private final MainActivity act;
    public SoenBridge(MainActivity a) { act = a; }
    @JavascriptInterface public int state() { int r = act.keys | act.latched; act.latched = 0; return r; }   // un appui très court reste visible une image
    // touches et nombre d'appuis en un seul échange (chaque échange avec le jeu coûte cher sur les petits appareils)
    @JavascriptInterface public int state2() { int r = (act.keys | act.latched) & 0xFFF; act.latched = 0; return r | ((act.presses & 0x7FFFF) << 12); }
    // touches réglables : codes des touches appuyées, dernier appui (numéro << 10 | code), nom d'une touche
    @JavascriptInterface public String codes() { StringBuilder sb = new StringBuilder(); for (int i = 1; i < 512; i++) if (act.down[i] || act.tap[i]) { act.tap[i] = false; sb.append(i).append(','); } return sb.toString(); }
    @JavascriptInterface public int lastKey() { return (act.codeSeq << 10) | (act.lastCode & 1023); }
    @JavascriptInterface public String keyName(int c) { return android.view.KeyEvent.keyCodeToString(c).replace("KEYCODE_", ""); }
    @JavascriptInterface public int presses() { return act.presses; }
    @JavascriptInterface public void seen() { if (!act.jsSeen) { act.jsSeen = true; act.runOnUiThread(this); } }
    public void run() { }   // (le message de contrôle « Le jeu reçoit la manette ! » est retiré)
}

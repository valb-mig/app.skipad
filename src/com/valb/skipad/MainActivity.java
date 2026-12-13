package com.valb.skipad;

import android.app.Activity;
import android.app.StatusBarManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.function.Consumer;

/**
 * Tela única: explica o app e abre as configurações de Acessibilidade
 * para o usuário ativar o serviço. Construída em código, sem layout XML.
 */
public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.parseColor("#0F0F0F"));
        int pad = dp(24);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("Skip Ad");
        title.setTextColor(Color.WHITE);
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);

        TextView info = new TextView(this);
        info.setText("Pula automaticamente os anúncios do YouTube.\n\n"
                + "Ative o serviço \"Skip Ad\" na tela de Acessibilidade "
                + "que vai abrir. Depois é só usar o YouTube normalmente.\n\n"
                + "Para pausar e religar, use o botão \"Skip Ad\" "
                + "nas configurações rápidas da barra de notificações.");
        info.setTextColor(Color.parseColor("#BBBBBB"));
        info.setTextSize(16);
        info.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        infoLp.topMargin = dp(20);
        infoLp.bottomMargin = dp(28);
        info.setLayoutParams(infoLp);

        Button btn = new Button(this);
        btn.setText("Abrir Acessibilidade");
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            }
        });

        root.addView(title);
        root.addView(info);
        root.addView(btn);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            root.addView(tileButton());
        }
        setContentView(root);
    }

    private Button tileButton() {
        Button btn = new Button(this);
        btn.setText("Adicionar nas configurações rápidas");
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                StatusBarManager sbm = getSystemService(StatusBarManager.class);
                sbm.requestAddTileService(
                        new ComponentName(MainActivity.this, SkipAdTile.class),
                        getString(R.string.app_name),
                        Icon.createWithResource(MainActivity.this, R.drawable.ic_tile),
                        getMainExecutor(),
                        new Consumer<Integer>() {
                            @Override
                            public void accept(Integer result) {
                                if (result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED) {
                                    Toast.makeText(MainActivity.this,
                                            "Já está nas configurações rápidas.",
                                            Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
            }
        });
        return btn;
    }

    private int dp(int value) {
        float d = getResources().getDisplayMetrics().density;
        return Math.round(value * d);
    }
}

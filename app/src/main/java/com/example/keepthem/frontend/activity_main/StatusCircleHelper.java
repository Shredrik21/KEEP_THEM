//Obs
package com.example.keepthem.frontend.activity_main;
import android.view.View;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.frontend.helpers.ConnectionStatusColorHelper;

public class StatusCircleHelper {

    //TODO: Поставить логгеры/сделать искючения
    public static void doCircle(View view, ConnectionStatus status, int count){
        if(view == null) return;

        View circleView = view.findViewById(R.id.circleView);
        TextView countText = view.findViewById(R.id.countText);

        if(circleView != null){
            circleView.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            ContextCompat.getColor(view.getContext(), ConnectionStatusColorHelper.of(status))
                    )
            );
        }
        if(countText != null){
            countText.setText(String.valueOf(count));
        }
    }
}

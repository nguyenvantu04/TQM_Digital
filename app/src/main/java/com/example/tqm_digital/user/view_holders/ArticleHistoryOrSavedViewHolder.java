package com.example.tqm_digital.user.view_holders;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.example.tqm_digital.R;
import com.example.tqm_digital.common.utils.DateTimeFormatterUtil;
import com.example.tqm_digital.user.view_items.ArticleViewItem;

public class ArticleHistoryOrSavedViewHolder extends BaseViewHolder<ArticleViewItem> {

    TextView category, title, time;
    ImageView thumbnail;
    public ArticleHistoryOrSavedViewHolder(@NonNull View itemView) {
        super(itemView);

        category = findViewById(R.id.category);
        title = findViewById(R.id.title);
        time = findViewById(R.id.saved_or_read_at);
        thumbnail = findViewById(R.id.thumbnail);
    }

    @Override
    public void onBindViewHolder(ArticleViewItem item) {
        DateTimeFormatterUtil format = new DateTimeFormatterUtil();
        category.setText(item.getArticle().category.getName());
        title.setText(item.getArticle().article.getTitle());
        time.setText(format.format(item.getArticle().article.getPublishedAt()));
        Glide.with(itemView.getContext())
                .load(item.getArticle().article.getThumbnailUrl())
                .transform(new CenterCrop(), new RoundedCorners(15))
                .into(thumbnail);

        itemView.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(itemView.getContext(), com.example.tqm_digital.user.activities.ArticleDetailActivity.class);
            intent.putExtra("articleId", item.getArticle().article.getId());
            itemView.getContext().startActivity(intent);
        });
    }
}

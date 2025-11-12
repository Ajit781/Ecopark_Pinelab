package adapters;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.drawable.GlideDrawable;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.vyoma.innovus.ecopark.R;
import java.util.ArrayList;

import data_object.EcoParkModel;
import data_object.bean.TicketTypeBean;
import utilities.listnerofRecyclerView.CustomItemClickListener;


/**
 * inner adapter to set reminder value from bean class to recyclerview
 */

public class TicketTypeRecyclerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private Activity mContext;

    CustomItemClickListener listener;
    EcoParkModel dataModel = EcoParkModel.getInstance();

    private ArrayList<TicketTypeBean> ticketTypeBeanArrayList;

    public class MyViewHolder extends RecyclerView.ViewHolder {

      TextView tv_TicketsType;
      CardView card_case;
      ImageView iv_icon;


        public MyViewHolder(View view) {
            super(view);

            tv_TicketsType = (TextView) view.findViewById(R.id.tv_TicketsType);
            card_case = (CardView) view.findViewById(R.id.card_case);
            iv_icon = (ImageView) view.findViewById(R.id.iv_icon);



        }
    }

    public TicketTypeRecyclerAdapter(ArrayList<TicketTypeBean> ticketTypeBeanArrayList, Activity mContext, CustomItemClickListener listener) {
        this.mContext = mContext;
        this.ticketTypeBeanArrayList = ticketTypeBeanArrayList;
        this.listener = listener;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder viewHolder = null;
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case 1: {
                View v = inflater.inflate(R.layout.inflate_tickets_type_list, parent, false);
                viewHolder = new MyViewHolder(v);
                final RecyclerView.ViewHolder finalViewHolder = viewHolder;
                v.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                       // listener.onItemClick(v, finalViewHolder.getPosition());
                    }
                });
                break;
            }
        }
        return viewHolder;
    }

    public void updatePost(TicketTypeBean post){
        try{

            ticketTypeBeanArrayList.set(ticketTypeBeanArrayList.indexOf(post), post);
            notifyItemChanged(ticketTypeBeanArrayList.indexOf(post));

        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public void onBindViewHolder(final RecyclerView.ViewHolder holder, final int position) {
        final TicketTypeBean geoPortalBean = ticketTypeBeanArrayList.get(holder.getAdapterPosition());
        switch (holder.getItemViewType()) {
            case 1: {
                final MyViewHolder viewholder = (MyViewHolder) holder;

                viewholder.tv_TicketsType.setText(geoPortalBean.getActivity_name());

                viewholder.card_case.setBackgroundColor(geoPortalBean.getBackground_card());
                viewholder.tv_TicketsType.setTextColor(geoPortalBean.getText_card());
                //  viewholder.iv_icon.setImageDrawable(mContext.getResources().getDrawable(R.drawable.boating));
             //   Log.e("Image_Path",geoPortalBean.getIcon_path());

                Glide.with(mContext)
                        .load(geoPortalBean.getIcon_path())
                        .diskCacheStrategy(DiskCacheStrategy.NONE)
                        .skipMemoryCache(true)
                        .listener(new RequestListener<String, GlideDrawable>() {
                            @Override
                            public boolean onException(Exception e, String model, Target<GlideDrawable> target, boolean isFirstResource) {
                                // progress.setVisibility(View.VISIBLE);
                                return false;
                            }

                            @Override
                            public boolean onResourceReady(GlideDrawable resource, String model, Target<GlideDrawable> target, boolean isFromMemoryCache, boolean isFirstResource) {
                                // progress.setVisibility(View.GONE);
                                return false;
                            }
                        })
                        .into(viewholder.iv_icon);
                //viewholder.iv_icon.setImageTintList(ColorStateList.valueOf(geoPortalBean.getBackground_card()));
                //viewholder.iv_icon.setColorFilter(Color.argb(255, 255, 255, 255));
                viewholder.iv_icon.setColorFilter(ContextCompat.getColor(mContext,
                        R.color.float_gray));
                viewholder.card_case.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                            listener.onItemClick(v, holder.getPosition());


                    }
                });

                break;
            }
        }
    }

    public int getItemViewType(int position) {

        return 1;
    }

    @Override
    public int getItemCount() {
        return ticketTypeBeanArrayList.size();
    }

   public TicketTypeBean getItem(int position) {
        return ticketTypeBeanArrayList.get(position);}
}

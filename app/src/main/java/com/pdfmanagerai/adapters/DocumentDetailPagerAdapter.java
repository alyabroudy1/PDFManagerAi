package com.pdfmanagerai.adapters;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.pdfmanagerai.fragments.ChatFragment;
import com.pdfmanagerai.fragments.PDFViewerFragment;
import com.pdfmanagerai.fragments.ParsedContentFragment;

/**
 * ViewPager2 adapter for document detail tabs.
 */
public class DocumentDetailPagerAdapter extends FragmentStateAdapter {

    public DocumentDetailPagerAdapter(@NonNull AppCompatActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new PDFViewerFragment();
            case 1:
                return new ParsedContentFragment();
            case 2:
                return new ChatFragment();
            default:
                return new PDFViewerFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}

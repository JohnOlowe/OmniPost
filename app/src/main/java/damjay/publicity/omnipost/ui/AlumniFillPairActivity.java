package damjay.publicity.omnipost.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import damjay.publicity.omnipost.R;
import damjay.publicity.omnipost.data.AppDatabase;
import damjay.publicity.omnipost.data.entity.Member;
import damjay.publicity.omnipost.scheduler.AlumniDesk;
import damjay.publicity.omnipost.scheduler.AlumniMerge;
import damjay.publicity.omnipost.scheduler.DateUtils;
import damjay.publicity.omnipost.scheduler.ScheduleCoordinator;
import damjay.publicity.omnipost.util.AppExecutors;
import damjay.publicity.omnipost.util.ExtraKeys;
import java.util.ArrayList;
import java.util.List;

/** Attach a Fill-in group number to a card that is already on the desk. */
public class AlumniFillPairActivity extends AppCompatActivity {
  private TextView title;
  private TextView subtitle;
  private TextView empty;
  private EditText search;
  private Adapter adapter;
  private Member stub;
  private final List<Member> roster = new ArrayList<>();
  private String query = "";

  @Override
  protected void onCreate(@Nullable Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_alumni_match);
    findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    title = findViewById(R.id.title);
    subtitle = findViewById(R.id.subtitle);
    empty = findViewById(R.id.empty);
    search = findViewById(R.id.search);
    title.setText(R.string.alumni_fill_pair_title);
    subtitle.setText(R.string.alumni_fill_pair_hint);
    search.setVisibility(View.VISIBLE);
    findViewById(R.id.pair_actions).setVisibility(View.GONE);
    RecyclerView list = findViewById(R.id.list);
    adapter = new Adapter(this::confirmPair);
    list.setLayoutManager(new LinearLayoutManager(this));
    list.setAdapter(adapter);
    search.addTextChangedListener(new TextWatcher() {
      @Override
      public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

      @Override
      public void onTextChanged(CharSequence s, int start, int before, int count) {}

      @Override
      public void afterTextChanged(Editable s) {
        query = s == null ? "" : s.toString();
        paintSuggestions();
      }
    });
    long id = getIntent().getLongExtra(ExtraKeys.MEMBER_ID, 0L);
    if (id <= 0L) {
      finish();
      return;
    }
    empty.setVisibility(View.VISIBLE);
    empty.setText(R.string.alumni_pair_wait);
    AppExecutors.query().execute(() -> {
      AppDatabase db = AppDatabase.get(this);
      Member found = db.memberDao().getById(id);
      List<Member> all = db.memberDao().getAllSync();
      AppExecutors.main(() -> {
        if (isFinishing() || isDestroyed()) {
          return;
        }
        if (found == null || !Member.isAlumni(found)) {
          finish();
          return;
        }
        stub = found;
        roster.clear();
        if (all != null) {
          roster.addAll(all);
        }
        paintStub();
        paintSuggestions();
      });
    });
  }

  private void paintStub() {
    String who = AlumniDesk.cardName(stub);
    title.setText(who);
    String phone = AlumniDesk.hasPhone(stub)
      ? AlumniDesk.displayPhone(stub.phone)
      : getString(R.string.alumni_no_number_short);
    subtitle.setText(getString(R.string.alumni_fill_pair_sheet, phone, who));
  }

  private void paintSuggestions() {
    List<AlumniMerge.Suggestion> rows = AlumniMerge.suggest(stub, roster, query, 20);
    adapter.replace(rows);
    boolean none = rows.isEmpty();
    empty.setText(R.string.alumni_fill_pair_empty);
    empty.setVisibility(none ? View.VISIBLE : View.GONE);
  }

  private void confirmPair(Member keeper) {
    Member fill = stub;
    if (fill == null || keeper == null) {
      return;
    }
    if (AlumniMerge.namesClash(keeper, fill)) {
      String keepName = AlumniDesk.cardName(keeper);
      String useName = AlumniDesk.cardName(fill);
      new MaterialAlertDialogBuilder(this)
        .setTitle(R.string.alumni_fill_pair_which_name)
        .setItems(
          new CharSequence[] {
            getString(R.string.alumni_fill_pair_keep_name, keepName),
            getString(R.string.alumni_fill_pair_use_name, useName)
          },
          (d, which) -> pairNow(keeper, which == 1))
        .show();
      return;
    }
    pairNow(keeper, !AlumniDesk.hasUsableName(keeper));
  }

  private void pairNow(Member keeper, boolean useStubName) {
    Member fill = stub;
    if (fill == null || keeper == null) {
      return;
    }
    AppExecutors.disk().execute(() ->
      ScheduleCoordinator.mergeFillIn(this, fill.id, keeper.id, useStubName));
    Toast.makeText(this, R.string.alumni_fill_paired, Toast.LENGTH_LONG).show();
    finish();
  }

  static class Adapter extends RecyclerView.Adapter<Adapter.Holder> {
    interface Listener {
      void onPair(Member member);
    }

    private final List<AlumniMerge.Suggestion> rows = new ArrayList<>();
    private final Listener listener;

    Adapter(Listener listener) {
      this.listener = listener;
    }

    void replace(List<AlumniMerge.Suggestion> next) {
      rows.clear();
      if (next != null) {
        rows.addAll(next);
      }
      notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
      View view = LayoutInflater.from(parent.getContext())
        .inflate(R.layout.item_alumni_suggestion, parent, false);
      return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
      holder.bind(rows.get(position), listener);
    }

    @Override
    public int getItemCount() {
      return rows.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
      private final TextView name;
      private final TextView meta;
      private final MaterialButton pair;

      Holder(View itemView) {
        super(itemView);
        name = itemView.findViewById(R.id.name);
        meta = itemView.findViewById(R.id.meta);
        pair = itemView.findViewById(R.id.btn_pair);
      }

      void bind(AlumniMerge.Suggestion item, Listener listener) {
        Member member = item.roster;
        name.setText(AlumniDesk.cardName(member));
        String where;
        if (item.noNumber) {
          where = itemView.getContext().getString(R.string.tab_no_number);
        } else if (item.notOnWhatsApp) {
          where = itemView.getContext().getString(R.string.tab_no_whatsapp)
            + " · "
            + AlumniDesk.displayPhone(member.phone);
        } else if (Member.isPastor(member)) {
          where = itemView.getContext().getString(R.string.tab_pastors)
            + " · "
            + AlumniDesk.displayPhone(member.phone);
        } else {
          where = AlumniDesk.displayPhone(member.phone);
        }
        String day = member.birthMonth > 0
          ? DateUtils.monthDayLabel(member.birthMonth, member.birthDay)
          : itemView.getContext().getString(R.string.alumni_no_sheet_birthday);
        if (item.birthdaySame) {
          day = day + " · " + itemView.getContext().getString(R.string.alumni_fill_pair_same_day);
        } else if (item.birthdayClash) {
          day = day + " · " + itemView.getContext().getString(R.string.alumni_fill_pair_clash_day);
        }
        meta.setText(where + " · " + day);
        pair.setText(R.string.alumni_fill_pair_this);
        pair.setOnClickListener(v -> listener.onPair(member));
      }
    }
  }
}

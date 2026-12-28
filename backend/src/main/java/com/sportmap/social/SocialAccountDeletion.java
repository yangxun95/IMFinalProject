package com.sportmap.social;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.sportmap.profile.AccountDeletionListener;

/**
 * 帳號真正刪除時（第 1 份 30 天後呼叫）：
 * 清掉這個人送出和收到的好友邀請、兩個方向的好友關係，會員名字改成「已刪除的使用者」。
 * 揪團和留言的紀錄留著，別人的揪團才不會少人，但看不到原本的名字。
 *
 * When an account is finally deleted (share 1 calls this after 30 days): removes the friend requests the user sent
 * and received and the friendships in both directions, and renames the member to "已刪除的使用者". Group-up
 * history stays so other people's group-ups keep their head count, without the original name.
 */
@Component
public class SocialAccountDeletion implements AccountDeletionListener {

    static final String DELETED_NAME = "已刪除的使用者";

    private final FriendRequestRepository friendRequests;
    private final FriendshipRepository friendships;
    private final MemberRepository members;

    SocialAccountDeletion(FriendRequestRepository friendRequests, FriendshipRepository friendships,
                          MemberRepository members) {
        this.friendRequests = friendRequests;
        this.friendships = friendships;
        this.members = members;
    }

    @Override
    @Transactional
    public void onAccountDeleted(long userId) {
        friendRequests.deleteByRequesterUserIdOrTargetUserId(userId, userId);
        members.findByUserId(userId).ifPresent(member -> {
            friendships.deleteByMember(member);
            friendships.deleteByFriend(member);
            member.name = DELETED_NAME;
            members.save(member);
        });
    }
}

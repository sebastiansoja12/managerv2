package com.warehouse.chat.infrastructure.adapter.secondary;

import com.warehouse.auth.CurrentTenantService;
import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.auth.UserApiService;
import com.warehouse.auth.infrastructure.dto.TenantIdDto;
import com.warehouse.chat.domain.vo.ChatParticipant;
import com.warehouse.chat.domain.vo.ChatRecipient;
import com.warehouse.commonassets.identificator.DepartmentCode;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.warehouse.chat.ChatFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ChatUserServiceAdapterTest {

    private final CurrentUserApiService currentUser = mock(CurrentUserApiService.class);
    private final CurrentTenantService currentTenant = mock(CurrentTenantService.class);
    private final UserApiService users = mock(UserApiService.class);
    private final ChatUserServiceAdapter adapter = new ChatUserServiceAdapter(currentUser, currentTenant, users);

    @Test
    void shouldUseExistingAuthenticatedUserAndOrganization() {
        when(currentUser.getCurrentUserId()).thenReturn(CURRENT_USER_ID);
        when(currentTenant.getCurrentTenantId()).thenReturn(TENANT_ID);

        assertThat(adapter.currentUserId()).isEqualTo(CURRENT_USER_ID);
        assertThat(adapter.currentTenantId()).isEqualTo(TENANT_ID);
    }

    @Test
    void shouldTranslateExternalRecipientToDomainValue() {
        when(users.findById(PARTICIPANT_USER_ID))
                .thenReturn(ChatUserFixture.recipient(false, new TenantIdDto(TENANT_ID.value())));

        assertThat(adapter.findRecipient(PARTICIPANT_USER_ID)).contains(new ChatRecipient(TENANT_ID, true));
    }

    @Test
    void shouldRepresentMissingRecipientAsEmpty() {
        assertThat(adapter.findRecipient(PARTICIPANT_USER_ID)).isEmpty();
    }

    @Test
    void shouldPreserveInactiveStatusAndAbsentOrganization() {
        when(users.findById(PARTICIPANT_USER_ID)).thenReturn(ChatUserFixture.recipient(true, null));

        assertThat(adapter.findRecipient(PARTICIPANT_USER_ID)).contains(new ChatRecipient(null, false));
    }

    @Test
    void shouldListActiveParticipantsOfWholeOrganization() {
        when(users.findAll()).thenReturn(List.of(
                ChatUserFixture.recipient(false, new TenantIdDto(TENANT_ID.value())),
                ChatUserFixture.recipient(true, new TenantIdDto(TENANT_ID.value()))));

        assertThat(adapter.findActiveParticipants()).containsExactly(new ChatParticipant(PARTICIPANT_USER_ID,
                "chat.user", "Chat", "User", new DepartmentCode("WAW-01"), "USER", TENANT_ID));
    }
}

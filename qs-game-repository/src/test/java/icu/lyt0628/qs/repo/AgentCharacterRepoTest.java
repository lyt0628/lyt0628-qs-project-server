package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.entity.AgentCharacter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;


@SpringBootTest
class AgentCharacterRepoTest {

    @Autowired
    private AgentCharacterRepo agentCharacterRepo;

    @Test
    void shouldSaveAndRetrieveAgentCharacter() {
        // 准备测试数据
        String entityRid = "69c170e1548ffc170a8cd950";
        AgentCharacter agent = new AgentCharacter();
        agent.setEntityRid(entityRid);
        agent.setLevel(5);
        agent.setClassId("agent_starved_corpose");

        // 保存 AgentCharacter 并验证
        Mono<AgentCharacter> saved = agentCharacterRepo.save(agent);

        StepVerifier.create(saved)
                .assertNext(savedAgent -> {
                    assertThat(savedAgent.getEntityRid()).isEqualTo(entityRid);
                    assertThat(savedAgent.getLevel()).isEqualTo(5);
                    assertThat(savedAgent.getClassId()).isEqualTo("agent_starved_corpose");
                })
                .verifyComplete();

        // 额外验证：通过 ID 查询也能得到相同数据
        Mono<AgentCharacter> found = agentCharacterRepo.findById(entityRid);
        StepVerifier.create(found)
                .assertNext(foundAgent -> {
                    assertThat(foundAgent.getLevel()).isEqualTo(5);
                    assertThat(foundAgent.getClassId()).isEqualTo("agent_starved_corpose");
                })
                .verifyComplete();

        // 清理测试数据（可选，根据需求决定是否删除）
//        agentCharacterRepo.deleteById(entityRid).block();
    }
}
# Agent Memory Guidelines for PWF

This project uses **AgentMemory** (`rohitg00/agentmemory`) as a persistent long-term memory system across sessions, scoped strictly to this repository (`.agentmemory/`).

## Core Rules for Coding Agents

1. **Recall Context at the Start of Complex Tasks**:
   - When starting complex tasks or checking for established conventions, user preferences, or architecture decisions, query `memory_recall` or `memory_smart_search`.
   - Example:
     ```json
     {
       "query": "architecture patterns decisions conventions"
     }
     ```

2. **Save Decisions & Lessons Learned**:
   - Whenever an important architecture decision, user preference, workflow rule, or bug resolution pattern is established, persist it using `memory_save`.
   - Example:
     ```json
     {
       "content": "Detailed description of decision or lesson",
       "type": "architecture",
       "concepts": "tag1, tag2",
       "files": "relevant/file/path"
     }
     ```

3. **Strict Workspace Isolation**:
   - All memories for this workspace are stored locally in `./.agentmemory/standalone.json`.
   - Never mix memories with other projects or global state.

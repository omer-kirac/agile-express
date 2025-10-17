import TaskCard from './TaskCard';
import { Droppable } from '@hello-pangea/dnd';
import './Column.css';

const Column = ({ id, title, color, tasks, members, onDelete }) => {
  return (
    <div className="column">
      <div className="column-header" style={{ borderTopColor: color }}>
        <h2>{title}</h2>
        <span className="task-count">{tasks.length}</span>
      </div>
      <Droppable droppableId={id}>
        {(provided) => (
          <div
            className="column-content"
            ref={provided.innerRef}
            {...provided.droppableProps}
          >
            {tasks.map((task, index) => (
              <TaskCard 
                key={task.id} 
                task={task} 
                index={index} 
                projectId={task.projectId} 
                sprintId={task.sprintId}
                members={members}
                onDelete={onDelete}
              />
            ))}
            {provided.placeholder}
          </div>
        )}
      </Droppable>
    </div>
  );
};

export default Column;
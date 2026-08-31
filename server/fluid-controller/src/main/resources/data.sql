DELETE FROM task_items;
INSERT INTO task_items (name, completed, recurring, taskType, priorityQuadrant, duration, userPreference) VALUES ('Finish Project Proposal', false, false, 'NEED', 1, 60, 5.0);
INSERT INTO task_items (name, completed, recurring, taskType, priorityQuadrant, duration, userPreference) VALUES ('Drink 2L of Water', true, true, 'WANT', 2, 5, 5.0);
INSERT INTO task_items (name, completed, recurring, taskType, priorityQuadrant, duration, userPreference) VALUES ('Morning Exercise', false, true, 'NEED', 2, 30, 5.0);

DELETE FROM habits;
INSERT INTO habits (name, frequencyPerWeek, totalCompletions, category, completed) VALUES ('Reading', 5, 10, 'Personal Growth', false);
INSERT INTO habits (name, frequencyPerWeek, totalCompletions, category, completed) VALUES ('Meditation', 7, 20, 'Wellness', true);

DELETE FROM schedules;
INSERT INTO schedules (name, startTime, endTime, dayOfWeek, completed) VALUES ('Work', '09:00:00', '17:00:00', 'MONDAY', true);
INSERT INTO schedules (name, startTime, endTime, dayOfWeek, completed) VALUES ('Work', '09:00:00', '17:00:00', 'TUESDAY', true);
INSERT INTO schedules (name, startTime, endTime, dayOfWeek, completed) VALUES ('Work', '09:00:00', '17:00:00', 'WEDNESDAY', true);
INSERT INTO schedules (name, startTime, endTime, dayOfWeek, completed) VALUES ('Work', '09:00:00', '17:00:00', 'THURSDAY', false);
INSERT INTO schedules (name, startTime, endTime, dayOfWeek, completed) VALUES ('Work', '09:00:00', '17:00:00', 'FRIDAY', false);

# Agenda Meeting 4
|||
| --- | --- | 
| Date: | 18/12/2024 |
| Time: | 16:45 - 17:19 |
| Location: | DW PC1 Cubicle 2 |
| Chair | David Dumitrică |
| Minute Taker | Andrey Petrov |
| Attendees: | Finn Duivesteijn, Diego Gaander, Pascal Gierejkiewicz, Mike van Huet |
## Agenda Items
- **Opening by Chair**
	 - [X] Check-in: How is everyone doing? (2 min)
	 - [X] Approval of the agenda: Does anyone have any additions? (1 min)
	 - [X] Approval of last minutes: Did everyone read the minutes from the previous meeting? (3 min)
	 - [X] Team announcements (1 min) - 1 min
	 - [X] Announcements by the TA (3 min) - 1 min
	 - [X] Presentation of the current app to TA (4 min) - 2.5 min
-  **Talking Points** 
	 - Tasks & Planning review. What can be improved/changed? What should we keep doing? (7 min)
		 - [X] Issue Description - 2.5 min
		 - [X] Planning & Milestones - 2 min
		 - [X] Time tracking - 1 min
		 - [X] Feedback on current Issues - 6 min
	- [X] Structure of the [Collections](https://brightspace.tudelft.nl/d2l/le/content/680691/viewContent/4053908/View). Decide what is 'Default', 'All' and how we prepare the Config file (2 min) - 10 min
	- [X] [Technology](https://brightspace.tudelft.nl/d2l/lms/dropbox/user/folder_submit_files.d2l?db=150176&grpid=736565&isprv=0&bp=0&ou=680691), graded this Friday. How to prepare for it, what to improve? (4 min) - 3.5 min
	- [X] Basic Requirements almost done, discussion may be needed upon how we setup the server (1-2 min) - 1.5 min
	- [X] Looking ahead: Add/improve features if enough time (tags, embedded files) (1-2 min) - 5 min
-  **Summarize Action Points** (4 min)
-  **Feedback Round**
	 - [X] What went well and what can be improved next time? (3 min)
- **Planned Meeting Duration vs Actual Duration**
- **Question Round**: 
	 - [ ] Additions or questions by team members or TA. (3 min)
- **Closure**

# Meeting Notes
- Testing
	- Avoid bogus testing, but tests don't have to be too proper either

- Announcements by the TA
    - Deadline for technology is this friday
    - TA feedback for buddycheck is now avaliable on brightspace

- Issue Description
	- Issue descriptions should be clear even to people who don't know the structure of our code

- Planning & Milestones
	- We should split milestones based on the weekly tasks, not backlog contents
	- Milestone title and description can be a summary of the weekly tasks

- Time tracking
	- Make it a habbit to track time taken for issues

- Feedback on current Issues
	- Altered wording for issues #25 and #29 to reflect changes decided on for "All" collection

- Structure of the [Collections](https://brightspace.tudelft.nl/d2l/le/content/680691/viewContent/4053908/View). Decide what is 'Default', 'All' and how we prepare the Config file
    - "All" colection should not exist, we will just show notes from all connected collections
    - Default collection won't always exist
    - We should give user an option to set a default collection, but it doesn't have to be forced
    - We could have a user dependant "All" collection, which is stored in the config file

- [Technology](https://brightspace.tudelft.nl/d2l/lms/dropbox/user/folder_submit_files.d2l?db=150176&grpid=736565&isprv=0&bp=0&ou=680691), graded this Friday. How to prepare for it, what to improve?
    - We should be good for the criteria
    - Refactor if something is needed after feedback is recieved
    - Service, controller and repository connections may be implemented incorrectly, as service shouldn't have a repository

- Basic Requirements almost done, discussion may be needed upon how we setup the server
    - Issue has been tried before unsuccessfully, we may need to consult someone with more experience

- Looking ahead: Add/improve features if enough time (tags, embedded files)
    - We need to be finished with functionalities by end of week 8, and leave time to debug in week 9
    - We need to fix checkstyle(again)